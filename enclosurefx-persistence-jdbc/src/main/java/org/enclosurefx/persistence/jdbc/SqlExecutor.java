package org.enclosurefx.persistence.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Vendor-neutral JDBC statements sharing the TransactionManager's active connection. */
public final class SqlExecutor {
  private final TransactionManager transactions;

  public SqlExecutor(TransactionManager transactions) {
    this.transactions = Objects.requireNonNull(transactions);
  }

  public <T> List<T> query(String sql, StatementBinder binder, RowMapper<T> mapper) {
    Objects.requireNonNull(mapper);
    try {
      return transactions.withConnection(connection -> {
        try (var statement = connection.prepareStatement(sql)) {
          binder.bind(statement);
          try (var result = statement.executeQuery()) {
            var rows = new ArrayList<T>();
            while (result.next()) {
              rows.add(mapper.map(result));
            }
            return rows;
          }
        }
      });
    } catch (SQLException e) {
      throw new JdbcException("SQL query failed: " + sql, e);
    }
  }

  public <T> List<T> query(String sql, RowMapper<T> mapper) {
    return query(sql, StatementBinder.none(), mapper);
  }

  public int update(String sql, StatementBinder binder) {
    try {
      return transactions.withConnection(connection -> {
        try (var statement = connection.prepareStatement(sql)) {
          binder.bind(statement);
          return statement.executeUpdate();
        }
      });
    } catch (SQLException e) {
      throw new JdbcException("SQL update failed: " + sql, e);
    }
  }

  public int[] batch(String sql, Iterable<? extends StatementBinder> rows) {
    try {
      return transactions.withConnection(connection -> {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
          for (var row : rows) {
            statement.clearParameters();
            row.bind(statement);
            statement.addBatch();
          }
          return statement.executeBatch();
        }
      });
    } catch (SQLException e) {
      throw new JdbcException("SQL batch failed: " + sql, e);
    }
  }
}
