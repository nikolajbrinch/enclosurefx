package org.enclosurefx.persistence.jdbc;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javax.sql.DataSource;

/** One connection per transaction, scoped to the calling thread. */
public final class TransactionManager {
  private static final Logger LOG = LogManager.getLogger(TransactionManager.class);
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
    boolean committed = false;
    T result = null;
    try (var connection = dataSource.getConnection()) {
      boolean originalAutoCommit = connection.getAutoCommit();
      connection.setAutoCommit(false);
      current.set(connection);

      Throwable failure = null;
      try {
        result = work.execute();
        connection.commit();
        committed = true;
      } catch (Exception | Error primary) {
        failure = primary;
        try {
          connection.rollback();
        } catch (SQLException rollbackFailure) {
          primary.addSuppressed(rollbackFailure);
        }
      } finally {
        // Never allow auto-commit restoration to conceal a work/commit failure.
        current.remove();
        try {
          connection.setAutoCommit(originalAutoCommit);
        } catch (SQLException restoreFailure) {
          if (failure != null) {
            failure.addSuppressed(restoreFailure);
          } else if (committed) {
            logPostCommitCleanupFailure("restore auto-commit", restoreFailure);
          } else {
            failure = restoreFailure;
          }
        }
      }

      if (failure != null) {
        throw propagate(failure);
      }
    } catch (SQLException failure) {
      // An exception from close() after a completed commit must not invite a retry.
      if (committed) {
        logPostCommitCleanupFailure("close connection", failure);
      } else {
        throw new JdbcException("Cannot manage JDBC transaction", failure);
      }
    }
    return result;
  }

  private static void logPostCommitCleanupFailure(String operation, SQLException failure) {
    LOG.warn("Transaction committed; JDBC cleanup failed while {}: {}", operation, failure.toString());
    LOG.debug("JDBC cleanup failure after successful commit", failure);
  }

  private static RuntimeException propagate(Throwable failure) {
    if (failure instanceof RuntimeException runtime) {
      return runtime;
    }
    if (failure instanceof Error error) {
      throw error;
    }
    return new JdbcException("Transaction failed", failure);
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
