package org.enclosurefx.driver.persistence.v1;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

public final class V1DatabaseInitializer implements org.enclosurefx.driver.persistence.DatabaseInitializer {
  public static final String FORMAT_VERSION = "1.0";

  @Override public void initialize(Connection connection) throws SQLException {
    executeResource(connection, "schema.sql");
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
