package org.enclosurefx.driver.persistence.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class V1DatabaseInitializerTest {
  @Test
  void createsVersionedDriverSchema() throws Exception {
    var name = "jdbc:hsqldb:mem:drivers_" + UUID.randomUUID().toString().replace("-", "");
    try (var connection = DriverManager.getConnection(name, "SA", "")) {
      var initializer = new V1DatabaseInitializer();
      initializer.initializeOrValidate(connection);
      initializer.initializeOrValidate(connection);
      assertEquals("1.0",
          new DatabaseVersionReader().read(connection));
      for (var table : List.of("MANUFACTURERS", "DRIVERS", "DRIVER_CATALOG_METADATA",
          "DRIVER_DATASETS", "DRIVER_PRODUCT_CODES")) {
        try (var rs = connection.getMetaData().getTables(null, null, table, new String[]{"TABLE"})) {
          assertTrue(rs.next(), table);
        }
      }
      var columns = Map.of(
          "DRIVERS", List.of("FS", "QES", "VAS", "XMAX", "PROGRAM_POWER",
              "REFERENCE_EFFICIENCY", "NOMINAL_IMPEDANCE"),
          "DRIVER_CATALOG_METADATA", List.of("DRIVER_ID", "VERIFICATION_STATUS", "ALIASES_JSON",
              "VERIFIED_BY_JSON", "NOMINAL_IMPEDANCE_SOURCE_JSON", "DEFAULT_DATASET_ID",
              "REJECTED_JSON", "NOTE", "ATTRIBUTES_JSON"),
          "DRIVER_DATASETS", List.of("DRIVER_ID", "DATASET_ID", "ORDINAL_POSITION", "KIND",
              "ORIGIN_JSON", "PARAMETERS_JSON", "VOICE_COILS_JSON", "CALCULATED_IN_SOURCE_JSON",
              "EXTRA_JSON", "NOTE", "ATTRIBUTES_JSON"),
          "DRIVER_PRODUCT_CODES", List.of("DRIVER_ID", "ORDINAL_POSITION", "CODE_TYPE",
              "CODE_VALUE", "SOURCE_URL", "RETRIEVED", "ATTRIBUTES_JSON"));
      for (var table : columns.keySet()) {
        for (var column : columns.get(table)) {
          try (var rs = connection.getMetaData().getColumns(null, null, table, column)) {
            assertTrue(rs.next(), table + "." + column);
          }
        }
      }
    }
  }

  @Test
  void rejectsObsoletePreReleaseSchemaEvenWithTheSameVersion() throws Exception {
    var name = "jdbc:hsqldb:mem:drivers_" + UUID.randomUUID().toString().replace("-", "");
    try (var connection = DriverManager.getConnection(name, "SA", "");
         var statement = connection.createStatement()) {
      statement.execute("CREATE TABLE DATABASE_VERSION (VERSION LONGVARCHAR NOT NULL)");
      statement.execute("INSERT INTO DATABASE_VERSION VALUES ('1.0')");
      statement.execute("CREATE TABLE MANUFACTURERS (NAME LONGVARCHAR NOT NULL)");
      statement.execute("CREATE TABLE DRIVERS (MODEL LONGVARCHAR NOT NULL)");
      statement.execute("INSERT INTO DRIVERS VALUES ('existing user driver')");
      var failure = assertThrows(SQLException.class,
          () -> new V1DatabaseInitializer().initializeOrValidate(connection));
      assertTrue(failure.getMessage().contains("missing DRIVER_CATALOG_METADATA"));
      assertEquals("1.0", new DatabaseVersionReader().read(connection));
      try (var rows = statement.executeQuery("SELECT MODEL FROM DRIVERS")) {
        assertTrue(rows.next());
        assertEquals("existing user driver", rows.getString(1));
      }
    }
  }

  @Test
  void rejectsUnsupportedFormatVersionWithoutChangingIt() throws Exception {
    var name = "jdbc:hsqldb:mem:drivers_" + UUID.randomUUID().toString().replace("-", "");
    try (var connection = DriverManager.getConnection(name, "SA", "");
         var statement = connection.createStatement()) {
      statement.execute("CREATE TABLE DATABASE_VERSION (VERSION LONGVARCHAR NOT NULL)");
      statement.execute("INSERT INTO DATABASE_VERSION VALUES ('1.1')");
      var failure = assertThrows(SQLException.class,
          () -> new V1DatabaseInitializer().initializeOrValidate(connection));
      assertTrue(failure.getMessage().contains("expected 1.0"));
      assertEquals("1.1", new DatabaseVersionReader().read(connection));
    }
  }
}
