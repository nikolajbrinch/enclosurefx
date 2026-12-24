package org.enclosurefx.driver.persistence.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.DriverManager;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class V1DatabaseInitializerTest {
  @Test
  void createsVersionedDriverSchema() throws Exception {
    var name = "jdbc:hsqldb:mem:drivers_" + UUID.randomUUID().toString().replace("-", "");
    try (var connection = DriverManager.getConnection(name, "SA", "")) {
      new V1DatabaseInitializer().initialize(connection);
      assertEquals("1.0",
          new DatabaseVersionReader().read(connection));
      for (var table : java.util.List.of("MANUFACTURERS", "DRIVERS")) {
        try (var rs = connection.getMetaData().getTables(null, null, table, new String[]{"TABLE"})) {
          assertTrue(rs.next(), table);
        }
      }
      for (var table : java.util.List.of("DRIVERS")) {
        for (var column : java.util.List.of("FS", "QES", "VAS", "XMAX", "PROGRAM_POWER",
            "REFERENCE_EFFICIENCY", "NOMINAL_IMPEDANCE")) {
          try (var rs = connection.getMetaData().getColumns(null, null, table, column)) {
            assertTrue(rs.next(), table + "." + column);
          }
        }
      }
    }
  }
}
