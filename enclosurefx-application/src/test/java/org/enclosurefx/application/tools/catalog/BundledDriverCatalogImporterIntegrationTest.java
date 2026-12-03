package org.enclosurefx.application.tools.catalog;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.persistence.v1.V1DatabaseInitializer;
import org.enclosurefx.persistence.v1.repositories.V1RepositoryFactory;
import org.enclosurefx.serialization.v1.catalog.BundledDriverCatalogDocument;
import org.enclosurefx.serialization.v1.catalog.DriverCatalogEntryMapperFactory;
import org.enclosurefx.serialization.v1.serialization.ObjectMapperFactory;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BundledDriverCatalogImporterIntegrationTest {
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
    var mapper = DriverCatalogEntryMapperFactory.create();
    var document = new BundledDriverCatalogDocument("enclosurefx-driver-catalog", 1,
        entries.stream().map(mapper::toDocument).toList());
    var output = new ByteArrayOutputStream();
    ObjectMapperFactory.create().writeValue(output, document);
    var importer = new BundledDriverCatalogImporter(repository);
    importer.importFrom(new ByteArrayInputStream(output.toByteArray()));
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
}
