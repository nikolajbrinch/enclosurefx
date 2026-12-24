package org.enclosurefx.application.services;

import static org.junit.jupiter.api.Assertions.*;

import static org.enclosurefx.domain.parameter.Parameters.missing;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.enclosurefx.driver.catalog.DriverService;
import org.enclosurefx.driver.catalog.DriverBundleService;
import org.enclosurefx.driver.catalog.DriverFileImportService;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.domain.loudspeaker.DriverConfigurations;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.domain.loudspeaker.DriverSelection;
import org.enclosurefx.domain.loudspeaker.Loudspeaker;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.driver.persistence.v1.V1DatabaseInitializer;
import org.enclosurefx.driver.persistence.v1.repositories.V1RepositoryFactory;
import org.enclosurefx.driver.io.bundle.DriverBundleCodec;
import org.enclosurefx.serialization.v1.serialization.WorkspaceSerializerFactory;
import org.enclosurefx.test.domain.TestDrivers;
import org.enclosurefx.workspace.Workspace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DriverBundleServiceIntegrationTest {
  private DataSource dataSource;
  private V1RepositoryFactory factory;
  private DriverService repository;

  @BeforeEach
  void setup() throws Exception {
    String url = "jdbc:hsqldb:mem:catalog_import_" + UUID.randomUUID().toString().replace("-", "");
    dataSource = new DataSource() {
      @Override public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, "SA", "");
      }
      @Override public Connection getConnection(String user, String password) throws SQLException {
        return DriverManager.getConnection(url, user, password);
      }
      @Override public java.io.PrintWriter getLogWriter() { return null; }
      @Override public void setLogWriter(java.io.PrintWriter out) {}
      @Override public void setLoginTimeout(int seconds) {}
      @Override public int getLoginTimeout() { return 0; }
      @Override public java.util.logging.Logger getParentLogger() { return java.util.logging.Logger.getGlobal(); }
      @Override public <T> T unwrap(Class<T> type) throws SQLException { throw new SQLException("Unsupported"); }
      @Override public boolean isWrapperFor(Class<?> type) { return false; }
    };
    try (var connection = dataSource.getConnection()) {
      new V1DatabaseInitializer().initialize(connection);
    }
    factory = new V1RepositoryFactory(dataSource);
    repository = new DriverService(factory.createDriverRepository(), factory.createManufacturerRepository(), factory::inTransaction);
  }

  private void importCatalog(List<DriverCatalogEntry> entries) throws Exception {
    var output = new ByteArrayOutputStream();
    new DriverBundleCodec().write(output, entries);
    new DriverBundleService(repository)
        .importSystem(new ByteArrayInputStream(output.toByteArray()));
  }

  @Test
  void replacingBundledCatalogPreservesUsersAndStableIdsAcrossRepositoryReopen() throws Exception {
    var userId = DriverId.create();
    var oldSystemId = DriverId.create();
    var newSystemId = DriverId.create();
    var driver = TestDrivers.eighteenSound10NW650Supplied();
    repository.save(new DriverCatalogEntry(userId, DriverSource.USER, driver));
    repository.save(new DriverCatalogEntry(oldSystemId, DriverSource.SYSTEM, driver));

    importCatalog(List.of(new DriverCatalogEntry(newSystemId, DriverSource.SYSTEM, driver)));

    var reopened = new DriverService(new V1RepositoryFactory(dataSource).createDriverRepository(),
        new V1RepositoryFactory(dataSource).createManufacturerRepository(), factory::inTransaction);
    assertEquals(oldSystemId, reopened.findById(oldSystemId).orElseThrow().id());
    assertEquals(userId, reopened.findById(userId).orElseThrow().id());
    assertEquals(DriverSource.USER, reopened.findById(userId).orElseThrow().source());
    assertEquals(driver, reopened.findById(userId).orElseThrow().driver());
    assertTrue(reopened.findById(newSystemId).isEmpty());
    assertEquals(DriverSource.SYSTEM, reopened.findById(oldSystemId).orElseThrow().source());
    assertEquals(2, reopened.count());
  }

  @Test
  void workspaceRetainsCatalogIdAndSnapshotAfterCatalogReplacement(@TempDir Path temp) throws Exception {
    var id = DriverId.create();
    var original = TestDrivers.eighteenSound10NW650Supplied();
    repository.save(new DriverCatalogEntry(id, DriverSource.SYSTEM, original));
    var entry = repository.findById(id).orElseThrow();
    var selection = new DriverSelection(entry.id(), entry.driver());
    var enclosure = new SealedEnclosure(missing(), new EnclosureLosses(missing(), missing()));
    var design = new LoudspeakerDesign(LoudspeakerDesignId.create(),
        new Loudspeaker("Snapshot", enclosure, selection, DriverConfigurations.single()),
        missing(), List.of());
    var workspace = Workspace.create("Catalogue reference");
    workspace.addDesign(design);
    var file = temp.resolve("design.efx");
    var serializer = WorkspaceSerializerFactory.create();
    serializer.write(file, workspace);

    var revised = TestDrivers.eighteenSound10NW650Minimal();
    assertNotEquals(original, revised);
    importCatalog(List.of(new DriverCatalogEntry(DriverId.create(), DriverSource.SYSTEM, revised)));

    assertEquals(revised, repository.findById(id).orElseThrow().driver());
    var restored = serializer.read(file).designs().getFirst().loudspeaker().driver();
    assertEquals(id, restored.catalogId());
    assertEquals(original, restored.driver());

    repository.delete(id);
    assertTrue(repository.findById(id).isEmpty());
    assertEquals(selection, serializer.read(file).designs().getFirst().loudspeaker().driver());
  }

  @Test
  void matchingSystemDriverKeepsItsIdWhenCatalogUsesUserId() throws Exception {
    var userId = DriverId.create();
    var oldSystemId = DriverId.create();
    var driver = TestDrivers.eighteenSound10NW650Supplied();
    repository.save(new DriverCatalogEntry(userId, DriverSource.USER, driver));
    repository.save(new DriverCatalogEntry(oldSystemId, DriverSource.SYSTEM, driver));

    // A matching SYSTEM driver is updated in place; its incoming catalog UUID is not a primary key.
    importCatalog(List.of(new DriverCatalogEntry(userId, DriverSource.SYSTEM, driver)));

    var reopened = new DriverService(new V1RepositoryFactory(dataSource).createDriverRepository(),
        new V1RepositoryFactory(dataSource).createManufacturerRepository(), factory::inTransaction);
    assertEquals(2, reopened.count());
    assertEquals(DriverSource.SYSTEM, reopened.findById(oldSystemId).orElseThrow().source());
    assertEquals(DriverSource.USER, reopened.findById(userId).orElseThrow().source());
  }

  @Test
  void rejectsInvalidCatalogBeforeChangingDatabase() throws Exception {
    var oldSystemId = DriverId.create();
    var driver = TestDrivers.eighteenSound10NW650Supplied();
    repository.save(new DriverCatalogEntry(oldSystemId, DriverSource.SYSTEM, driver));
    assertThrows(IllegalArgumentException.class,
        () -> importCatalog(List.of(new DriverCatalogEntry(DriverId.create(), DriverSource.USER, driver))));
    assertEquals(1, repository.count());
    assertTrue(repository.findById(oldSystemId).isPresent());
  }
  @Test
  void exportsOnlyUserDriversThroughTheSharedBundleReader() throws Exception {
    var driver = TestDrivers.eighteenSound10NW650Supplied();
    repository.save(new DriverCatalogEntry(DriverId.create(), DriverSource.USER, driver));
    repository.save(new DriverCatalogEntry(DriverId.create(), DriverSource.SYSTEM, driver));

    var output = new ByteArrayOutputStream();
    new DriverBundleService(repository).exportUsersCompressed(output);
    var restored = new DriverBundleCodec()
        .readCompressed(new ByteArrayInputStream(output.toByteArray()));
    assertEquals(1, restored.size());
    assertEquals(DriverSource.USER, restored.getFirst().source());
    assertEquals(driver, restored.getFirst().driver());
  }

  @Test
  void importsIndividualWinIsdAndVituixCadFilesIntoUserDatabase() throws Exception {
    var service = new DriverFileImportService(repository);
    try (var source = DriverBundleServiceIntegrationTest.class
        .getResourceAsStream("/drivers/winisd-test/Adire Audio AV3.wdr")) {
      assertNotNull(source);
      var id = service.importWinIsd(source);
      var entry = repository.findById(id).orElseThrow();
      assertEquals(DriverSource.USER, entry.source());
      assertEquals("AV3", entry.driver().model());
    }

    var tsv = """
        Manufacturer\tModel\tType\tStatus\tSize [in]\tRe [ohm]\tfs [Hz]\tQms\tQes\tQts\tRms [Ns/m]\tMms [g]\tCms [mm/N]\tVas [l]\tSd [cm2]\tBL [Tm]\tPmax [W]\tXmax [mm]\tLe [mH]
        Eighteen Sound\t10NW650\tW\tActive\t10\t5\t51\t8\t0.29\t0.28\t1.375\t34\t0.2838\t48\t346\t13.706\t300\t7\t0.7
        """;
    var ids = service.importVituixCad(new ByteArrayInputStream(
        tsv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    assertEquals(1, ids.size());
    var entry = repository.findById(ids.getFirst()).orElseThrow();
    assertEquals(DriverSource.USER, entry.source());
    assertEquals("10NW650", entry.driver().model());
    assertEquals(2, repository.findBySource(DriverSource.USER).size());
  }

}
