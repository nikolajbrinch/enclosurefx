package org.enclosurefx.application.services;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.enclosurefx.driver.catalog.DriverService;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.driver.Driver;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.driver.persistence.v1.V1DatabaseInitializer;
import org.enclosurefx.driver.persistence.v1.repositories.V1RepositoryFactory;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DriverServiceTest {
  private DriverService repository;

  @BeforeEach void setup() throws Exception {
    String url = "jdbc:hsqldb:mem:v1_" + UUID.randomUUID().toString().replace("-", "");
    var source = new DataSource() {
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
      @Override public <T> T unwrap(Class<T> type) throws SQLException { throw new SQLException("Not supported"); }
      @Override public boolean isWrapperFor(Class<?> type) { return false; }
    };
    try (var connection = source.getConnection()) {
      new V1DatabaseInitializer().initialize(connection);
    }
    var factory = new V1RepositoryFactory(source);
    repository = new DriverService(factory.createDriverRepository(), factory.createManufacturerRepository(), factory::inTransaction);
  }

  private static void assertDriverEquals(Driver expected, Driver actual) {
    assertEquals(expected.manufacturer(), actual.manufacturer());
    assertEquals(expected.model(), actual.model());
    assertEquals(expected.active(), actual.active());
    assertEquals(expected.nominalDiameter(), actual.nominalDiameter());
    assertEquals(expected.nominalImpedance(), actual.nominalImpedance());
    assertEquals(expected.parameters(), actual.parameters());
    assertEquals(expected.limits(), actual.limits());
    assertEquals(expected.characteristics(), actual.characteristics());
  }

  @Test void preservesEveryParameterIncludingMissingAndSuppliedOrigins() {
    var original = TestDrivers.eighteenSound10NW650Supplied();
    var id = repository.save(DriverSource.USER, original);
    var loaded = repository.findById(id).orElseThrow();
    assertEquals(id, loaded.id());
    assertEquals(DriverSource.USER, loaded.source());
    assertDriverEquals(original, loaded.driver());
    assertEquals(1, repository.count());
  }

  @Test void preservesBundledAndUserCatalogSeparation() {
    var driver = TestDrivers.eighteenSound10NW650Supplied();
    var bundled = repository.save(DriverSource.SYSTEM, driver);
    var user = repository.save(DriverSource.USER, driver);
    assertEquals(2, repository.count());
    assertEquals(List.of(bundled), repository.findIdsBySource(DriverSource.SYSTEM));
    assertEquals(List.of(user), repository.findIdsBySource(DriverSource.USER));
    assertEquals(bundled, repository.findMatchingId(DriverSource.SYSTEM, driver).orElseThrow());
    assertEquals(user, repository.findMatchingId(DriverSource.USER, driver).orElseThrow());
    assertDriverEquals(driver, repository.findById(user).orElseThrow().driver());
    repository.deleteBySource(DriverSource.SYSTEM);
    assertTrue(repository.findById(bundled).isEmpty());
    assertTrue(repository.findById(user).isPresent());
    assertEquals(1, repository.count());
  }

  @Test void updatesWithoutChangingStableUuid() {
    var initial = TestDrivers.eighteenSound10NW650Supplied();
    var id = repository.save(DriverSource.USER, initial);
    var updated = TestDrivers.eighteenSound10NW650Minimal();
    repository.update(new DriverCatalogEntry(id, DriverSource.USER, updated));
    var loaded = repository.findById(id).orElseThrow();
    assertEquals(id, loaded.id());
    assertDriverEquals(updated, loaded.driver());
    assertEquals(1, repository.count());
    assertEquals(id, repository.findMatchingId(DriverSource.USER, updated).orElseThrow());
  }

  @Test void supportsExplicitIdsAndDeletion() {
    var id = DriverId.create();
    var driver = TestDrivers.smallReferenceDriver();
    repository.save(new DriverCatalogEntry(id, DriverSource.USER, driver));
    assertEquals(id, repository.findById(id).orElseThrow().id());
    assertEquals(1, repository.findAll().size());
    repository.delete(id);
    assertTrue(repository.findById(id).isEmpty());
    assertTrue(repository.findById(DriverId.create()).isEmpty());
    assertEquals(0, repository.count());
  }

  @Test void rejectsUpdatesForUnknownDrivers() {
    var entry = new DriverCatalogEntry(DriverId.create(), DriverSource.USER,
        TestDrivers.eighteenSound10NW650Supplied());
    assertThrows(IllegalArgumentException.class, () -> repository.update(entry));
    assertEquals(0, repository.count());
  }
}
