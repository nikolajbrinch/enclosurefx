package org.enclosurefx.driver.persistence.v1;

import java.sql.Connection;
import java.sql.SQLException;

public final class DatabaseVersionReader {
  public String read(Connection connection) throws SQLException {
    try (var statement = connection.prepareStatement("SELECT VERSION FROM DATABASE_VERSION");
         var result = statement.executeQuery()) {
      if (!result.next()) throw new SQLException("Database version missing");
      String version = result.getString(1);
      if (version == null || version.isBlank()) throw new SQLException("Database version is empty");
      if (result.next()) throw new SQLException("Multiple database versions found");
      return version;
    }
  }
}
