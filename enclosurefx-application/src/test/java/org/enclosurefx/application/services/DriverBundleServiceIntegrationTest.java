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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;
import org.enclosurefx.driver.catalog.DriverService;
import org.enclosurefx.driver.catalog.DriverBundleService;
import org.enclosurefx.driver.catalog.DriverFileImportService;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.CatalogDriverType;
import org.enclosurefx.driver.catalog.domain.CatalogParameter;
import org.enclosurefx.driver.catalog.domain.CatalogUnit;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.CoilWiring;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.DatasetKind;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.Origin;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.OriginFormat;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.OriginVariant;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.ProductCodeType;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.SourceEncoding;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.VerificationSource;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.Dataset;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.ProductCode;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.SourceQuantity;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.VerificationStatus;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.VoiceCoils;
import org.enclosurefx.domain.driver.LoudspeakerDriver;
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

  private static DriverCatalogData catalogData() {
    var original = new Dataset("import", DatasetKind.MEASUREMENT,
        new Origin(OriginFormat.WDR, OriginVariant.PLAIN, SourceEncoding.ASCII,
            Map.of("file", "sources/winisd/driver.wdr", "record", 4)),
        Map.of(CatalogParameter.FS, new SourceQuantity("51.00", CatalogUnit.HERTZ)), null, List.of(),
        Map.of("sourceFields", List.of("Fs", "Re")), null, Map.of());
    var source = new Dataset("manufacturer", DatasetKind.DATASHEET,
        new Origin(OriginFormat.DATASHEET_PDF, null, null,
            Map.of("url", "https://example.test/driver.pdf", "pages", List.of(1, 2), "version", "2026-01")),
        Map.of(CatalogParameter.FS, new SourceQuantity("50.0", CatalogUnit.HERTZ),
            CatalogParameter.LE, new SourceQuantity("0.500", CatalogUnit.MILLIHENRY, Map.of("frequencyHz", 1000))),
        new VoiceCoils(2, CoilWiring.SERIES, Map.of("variant", "8 ohm")),
        List.of(CatalogParameter.QTS), Map.of("curve", List.of(Map.of("x", 1, "y", 1.25))),
        "Original data as published", Map.of("sourceNote", "Keep"));
    var attributes = new LinkedHashMap<String, Object>();
    attributes.put("unavailable", null);
    attributes.put("flags", List.of(true, false));
    return new DriverCatalogData(CatalogDriverType.DRIVER, VerificationStatus.VERIFIED, List.of("10 NW 650", "Alias"),
        List.of(VerificationSource.MANUFACTURER, VerificationSource.DEALER_DATASHEET), List.of(
            new ProductCode(ProductCodeType.EAN, "0012345678905", "https://example.test/product",
                "2026-12-24", Map.of("region", "EU")),
            new ProductCode(ProductCodeType.MPN, "10NW650-8", null, null, Map.of())),
        new SourceQuantity("8.0", CatalogUnit.OHM, Map.of("asPublished", true)),
        "manufacturer", List.of(original, source),
        List.of(Map.of("origin", Map.of("file", "sources/old.txt"), "reason", "wrong variant")),
        "Review note", attributes);
  }

  private static DriverCatalogData revisedData(DriverCatalogData data) {
    return new DriverCatalogData(CatalogDriverType.DRIVER, VerificationStatus.VERIFIED, List.of("Revised alias"),
        data.verifiedBy(), List.of(data.productCodes().getLast()), data.nominalImpedance(),
        "manufacturer", List.of(data.datasets().getLast()), data.rejected(),
        "Revised review", data.attributes());
  }

  private long rows(String table) throws SQLException {
    try (var connection = dataSource.getConnection();
         var statement = connection.createStatement();
         var result = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
      result.next();
      return result.getLong(1);
    }
  }

  @Test
  void databaseRetainsCompleteCatalogStructureAndReplacesItAtomically() throws Exception {
    var driver = TestDrivers.eighteenSound10NW650Supplied();
    var id = DriverId.create();
    var original = new DriverCatalogEntry(id, DriverSource.USER, driver, catalogData());
    repository.save(original);

    assertEquals(original, repository.findById(id).orElseThrow());
    assertEquals(List.of(original), repository.findAll());
    assertEquals(1, rows("DRIVER_CATALOG_METADATA"));
    assertEquals(2, rows("DRIVER_DATASETS"));
    assertEquals(2, rows("DRIVER_PRODUCT_CODES"));
    try (var connection = dataSource.getConnection();
         var statement = connection.prepareStatement(
             "SELECT VERIFICATION_STATUS, VERIFIED_BY_JSON, ATTRIBUTES_JSON FROM DRIVER_CATALOG_METADATA WHERE DRIVER_ID = ?")) {
      statement.setObject(1, id.value());
      try (var result = statement.executeQuery()) {
        assertTrue(result.next());
        assertEquals("verified", result.getString(1));
        assertTrue(result.getString(2).contains("\"dealer-datasheet\""));
        assertTrue(result.getString(3).contains("\"driver\""));
      }
    }
    try (var connection = dataSource.getConnection();
         var statement = connection.prepareStatement(
             "SELECT DRIVER_ID FROM DRIVER_PRODUCT_CODES WHERE CODE_TYPE = ? AND CODE_VALUE = ?")) {
      statement.setString(1, "ean");
      statement.setString(2, "0012345678905");
      try (var result = statement.executeQuery()) {
        assertTrue(result.next());
        assertEquals(id.value(), UUID.fromString(result.getString(1)));
        assertFalse(result.next());
      }
    }

    var updated = new DriverCatalogEntry(id, DriverSource.USER, driver, revisedData(original.catalogData()));
    repository.update(updated);
    assertEquals(updated, repository.findById(id).orElseThrow());
    assertEquals(List.of(updated), repository.findAll());
    assertEquals(1, rows("DRIVER_DATASETS"));
    assertEquals(1, rows("DRIVER_PRODUCT_CODES"));

    repository.update(new DriverCatalogEntry(id, DriverSource.USER, driver));
    assertEquals(DriverCatalogData.empty(), repository.findById(id).orElseThrow().catalogData());
    assertEquals(0, rows("DRIVER_CATALOG_METADATA"));
    assertEquals(0, rows("DRIVER_DATASETS"));
    assertEquals(0, rows("DRIVER_PRODUCT_CODES"));

    repository.update(original);
    repository.delete(id);
    assertTrue(repository.findById(id).isEmpty());
    assertEquals(0, rows("DRIVER_CATALOG_METADATA"));
    assertEquals(0, rows("DRIVER_DATASETS"));
    assertEquals(0, rows("DRIVER_PRODUCT_CODES"));
  }

  @Test
  void bundleSynchronizationKeepsAllMetadataForNewAndMatchingEntries() throws Exception {
    var driver = TestDrivers.eighteenSound10NW650Supplied();
    var original = catalogData();
    var user = new DriverCatalogEntry(DriverId.create(), DriverSource.USER, driver, original);
    repository.save(user);
    importCatalog(List.of(new DriverCatalogEntry(DriverId.create(), DriverSource.SYSTEM, driver, original)));

    var id = repository.findMatchingId(DriverSource.SYSTEM, driver).orElseThrow();
    assertEquals(original, repository.findById(id).orElseThrow().catalogData());
    var updated = revisedData(original);
    importCatalog(List.of(new DriverCatalogEntry(DriverId.create(), DriverSource.SYSTEM, driver, updated)));
    var reopenedFactory = new V1RepositoryFactory(dataSource);
    var reopened = new DriverService(reopenedFactory.createDriverRepository(),
        reopenedFactory.createManufacturerRepository(), reopenedFactory::inTransaction);
    assertEquals(2, reopened.count());
    assertEquals(new DriverCatalogEntry(id, DriverSource.SYSTEM, driver, updated),
        reopened.findById(id).orElseThrow());
    assertEquals(user, reopened.findById(user.id()).orElseThrow());
    assertEquals(3, rows("DRIVER_DATASETS"));
    assertEquals(3, rows("DRIVER_PRODUCT_CODES"));

    importCatalog(List.of());
    assertTrue(repository.findById(id).isEmpty());
    assertEquals(user, repository.findById(user.id()).orElseThrow());
    assertEquals(1, rows("DRIVER_CATALOG_METADATA"));
    assertEquals(2, rows("DRIVER_DATASETS"));
    assertEquals(2, rows("DRIVER_PRODUCT_CODES"));
  }

  @Test
  void failedSynchronizationRollsBackPhysicalDriverAndMetadataTogether() throws Exception {
    var driver = TestDrivers.eighteenSound10NW650Supplied();
    var original = new DriverCatalogEntry(DriverId.create(), DriverSource.SYSTEM, driver, catalogData());
    repository.save(original);
    var invalid = new LoudspeakerDriver("", driver.model(), driver.active(),
        driver.nominalDiameter(), driver.nominalImpedance(), driver.parameters(),
        driver.limits(), driver.characteristics());
    var revised = new DriverCatalogEntry(DriverId.create(), DriverSource.SYSTEM,
        TestDrivers.eighteenSound10NW650Minimal(), revisedData(original.catalogData()));
    assertThrows(IllegalArgumentException.class, () -> repository.synchronize(DriverSource.SYSTEM,
        List.of(revised, new DriverCatalogEntry(DriverId.create(), DriverSource.SYSTEM, invalid))));
    assertEquals(original, repository.findById(original.id()).orElseThrow());
    assertEquals(1, repository.count());
    assertEquals(2, rows("DRIVER_DATASETS"));
    assertEquals(2, rows("DRIVER_PRODUCT_CODES"));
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
    var user = new DriverCatalogEntry(DriverId.create(), DriverSource.USER, driver, catalogData());
    repository.save(user);
    repository.save(new DriverCatalogEntry(DriverId.create(), DriverSource.SYSTEM, driver));

    var output = new ByteArrayOutputStream();
    new DriverBundleService(repository).exportUsersCompressed(output);
    var restored = new DriverBundleCodec()
        .readCompressed(new ByteArrayInputStream(output.toByteArray()));
    assertEquals(1, restored.size());
    assertEquals(user, restored.getFirst());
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
