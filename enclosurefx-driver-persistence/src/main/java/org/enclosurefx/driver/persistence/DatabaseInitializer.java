package org.enclosurefx.driver.persistence;

import java.sql.Connection;
import java.sql.SQLException;

/** Initializes the schema of a persistence format on an open JDBC connection. */
@FunctionalInterface
public interface DatabaseInitializer {
  void initialize(Connection connection) throws SQLException;
}
