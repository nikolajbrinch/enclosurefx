package org.enclosurefx.persistence.jdbc;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import javax.sql.DataSource;

/** One connection per transaction, scoped to the calling thread. */
public final class TransactionManager {
  private final DataSource dataSource;
  private final ThreadLocal<Connection> current = new ThreadLocal<>();

  public TransactionManager(DataSource dataSource) {
    this.dataSource = Objects.requireNonNull(dataSource);
  }

  public <T> T inTransaction(Work<T> work) {
    Objects.requireNonNull(work);
    if (current.get() != null) {
      try {
        return work.execute();
      } catch (RuntimeException | Error failure) {
        throw failure;
      } catch (Exception failure) {
        throw new JdbcException("Transaction work failed", failure);
      }
    }
    try (var connection = dataSource.getConnection()) {
      boolean originalAutoCommit = connection.getAutoCommit();
      connection.setAutoCommit(false);
      current.set(connection);
      try {
        T result = work.execute();
        connection.commit();
        return result;
      } catch (Exception | Error failure) {
        try {
          connection.rollback();
        } catch (SQLException rollbackFailure) {
          failure.addSuppressed(rollbackFailure);
        }
        if (failure instanceof RuntimeException runtime) {
          throw runtime;
        }
        if (failure instanceof Error error) {
          throw error;
        }
        throw new JdbcException("Transaction failed", failure);
      } finally {
        current.remove();
        connection.setAutoCommit(originalAutoCommit);
      }
    } catch (SQLException e) {
      throw new JdbcException("Cannot manage JDBC transaction", e);
    }
  }

  public void inTransaction(Runnable work) {
    inTransaction(() -> { work.run(); return null; });
  }

  <T> T withConnection(ConnectionWork<T> work) throws SQLException {
    var active = current.get();
    if (active != null) {
      return work.execute(active);
    }
    try (var connection = dataSource.getConnection()) {
      return work.execute(connection);
    }
  }

  @FunctionalInterface
  public interface Work<T> {
    T execute() throws Exception;
  }

  @FunctionalInterface
  interface ConnectionWork<T> {
    T execute(Connection connection) throws SQLException;
  }
}
