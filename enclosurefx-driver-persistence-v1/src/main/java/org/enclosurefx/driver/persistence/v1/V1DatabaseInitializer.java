package org.enclosurefx.driver.persistence.v1;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public final class V1DatabaseInitializer implements org.enclosurefx.driver.persistence.DatabaseInitializer {
  public static final String FORMAT_VERSION = "1.0";

  @Override public void initialize(Connection connection) throws SQLException {
    executeResource(connection, "schema.sql");
  }

  /** Create a fresh database or validate its existing format. No destructive migration. */
  public void initializeOrValidate(Connection connection) throws SQLException {
    if (!tableExists(connection, "DATABASE_VERSION")) {
      initialize(connection);
      return;
    }
    var version = new DatabaseVersionReader().read(connection);
    if (!FORMAT_VERSION.equals(version)) {
      throw new SQLException("Unsupported driver database format " + version
          + "; expected " + FORMAT_VERSION
          + ". Back up the database (and export USER drivers with a compatible application) "
          + "before explicitly recreating the development database. No data has been deleted.");
    }
    // Before the first release, older development databases may carry the
    // same version number but lack the final catalogue tables.
    for (var table : List.of("MANUFACTURERS", "DRIVERS", "DRIVER_CATALOG_METADATA",
        "DRIVER_DATASETS", "DRIVER_PRODUCT_CODES")) {
      if (!tableExists(connection, table)) {
        throw new SQLException("Incomplete or obsolete pre-release driver database schema "
            + version + ": missing " + table
            + ". Back up the database (and export USER drivers with a compatible application) "
            + "before explicitly recreating the development database. No data has been deleted.");
      }
    }
  }

  private static boolean tableExists(Connection connection, String table) throws SQLException {
    try (var tables = connection.getMetaData().getTables(null, null, table, new String[]{"TABLE"})) {
      while (tables.next()) {
        if (table.equals(tables.getString("TABLE_NAME"))) return true;
      }
      return false;
    }
  }

  private void executeResource(Connection connection, String resource) throws SQLException {
    final String script;
    try (var input = V1DatabaseInitializer.class.getResourceAsStream(resource)) {
      if (input == null) {
        throw new SQLException("Missing V1 schema resource: " + resource);
      }
      script = new String(input.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new SQLException("Unable to read V1 schema resource: " + resource, e);
    }

    try (var statement = connection.createStatement()) {
      for (String sql : script.split(";")) {
        if (!sql.isBlank()) {
          statement.execute(sql.strip());
        }
      }
    }
  }
}
