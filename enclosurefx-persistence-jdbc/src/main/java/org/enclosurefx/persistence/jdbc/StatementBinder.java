package org.enclosurefx.persistence.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;

@FunctionalInterface
public interface StatementBinder {
  void bind(PreparedStatement statement) throws SQLException;

  static StatementBinder none() {
    return statement -> {};
  }
}
