package org.enclosurefx.persistence.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;

/** Regression tests for primary, rollback, restore and close failure precedence. */
final class TransactionManagerFailureTest {

  @Test
  void workFailureRemainsPrimaryAndRetainsRollbackAndRestoreFailures() {
    var jdbc = new StubJdbc();
    jdbc.rollbackFailure = new SQLException("rollback");
    jdbc.restoreFailure = new SQLException("restore");
    var transactions = new TransactionManager(jdbc.dataSource());
    var primary = new IllegalArgumentException("work");

    var thrown = assertThrows(IllegalArgumentException.class,
        () -> transactions.inTransaction(() -> { throw primary; }));

    assertSame(primary, thrown);
    assertEquals(2, thrown.getSuppressed().length);
    assertSame(jdbc.rollbackFailure, thrown.getSuppressed()[0]);
    assertSame(jdbc.restoreFailure, thrown.getSuppressed()[1]);
    assertEquals(1, jdbc.rollbacks.get());
    assertEquals(1, jdbc.closes.get());
  }

  @Test
  void checkedWorkFailureIsWrappedAndRetainsSuppressedDetails() {
    var jdbc = new StubJdbc();
    jdbc.rollbackFailure = new SQLException("rollback");
    jdbc.restoreFailure = new SQLException("restore");
    var transactions = new TransactionManager(jdbc.dataSource());
    var primary = new Exception("checked work");

    var thrown = assertThrows(JdbcException.class,
        () -> transactions.inTransaction(() -> { throw primary; }));

    assertSame(primary, thrown.getCause());
    assertEquals(2, primary.getSuppressed().length);
    assertSame(jdbc.rollbackFailure, primary.getSuppressed()[0]);
    assertSame(jdbc.restoreFailure, primary.getSuppressed()[1]);
  }

  @Test
  void commitFailureRetainsRollbackAndRestoreErrorsAndDoesNotClaimCommit() {
    var jdbc = new StubJdbc();
    jdbc.commitFailure = new SQLException("commit");
    jdbc.rollbackFailure = new SQLException("rollback");
    jdbc.restoreFailure = new SQLException("restore");

    var thrown = assertThrows(JdbcException.class,
        () -> new TransactionManager(jdbc.dataSource()).inTransaction(() -> "value"));

    assertEquals("Transaction failed", thrown.getMessage());
    assertSame(jdbc.commitFailure, thrown.getCause());
    assertEquals(2, jdbc.commitFailure.getSuppressed().length);
    assertSame(jdbc.rollbackFailure, jdbc.commitFailure.getSuppressed()[0]);
    assertSame(jdbc.restoreFailure, jdbc.commitFailure.getSuppressed()[1]);
    assertEquals(1, jdbc.commits.get());
    assertEquals(1, jdbc.rollbacks.get());
  }

  @Test
  void restorationFailureAfterCommitReportsCommittedOutcomeWithoutRollback() {
    var jdbc = new StubJdbc();
    jdbc.restoreFailure = new SQLException("restore");

    var thrown = assertThrows(JdbcException.class,
        () -> new TransactionManager(jdbc.dataSource()).inTransaction(() -> "value"));

    assertEquals("Transaction committed but auto-commit restoration failed", thrown.getMessage());
    assertSame(jdbc.restoreFailure, thrown.getCause());
    assertEquals(1, jdbc.commits.get());
    assertEquals(0, jdbc.rollbacks.get());
    assertEquals(1, jdbc.closes.get());
  }

  @Test
  void closeFailureAfterSuccessfulCommitReportsCommittedOutcome() {
    var jdbc = new StubJdbc();
    jdbc.closeFailure = new SQLException("close");

    var thrown = assertThrows(JdbcException.class,
        () -> new TransactionManager(jdbc.dataSource()).inTransaction(() -> "value"));

    assertEquals("Transaction committed but JDBC connection close failed", thrown.getMessage());
    assertSame(jdbc.closeFailure, thrown.getCause());
    assertEquals(1, jdbc.commits.get());
    assertEquals(0, jdbc.rollbacks.get());
  }

  @Test
  void closeFailureDoesNotMaskPrimaryWorkFailure() {
    var jdbc = new StubJdbc();
    jdbc.closeFailure = new SQLException("close");
    var primary = new IllegalArgumentException("work");

    var thrown = assertThrows(IllegalArgumentException.class,
        () -> new TransactionManager(jdbc.dataSource()).inTransaction(() -> { throw primary; }));

    assertSame(primary, thrown);
    assertEquals(1, thrown.getSuppressed().length);
    assertSame(jdbc.closeFailure, thrown.getSuppressed()[0]);
  }

  @Test
  void threadLocalIsRemovedAfterRestorationFailure() {
    var jdbc = new StubJdbc();
    jdbc.restoreFailure = new SQLException("restore");
    var transactions = new TransactionManager(jdbc.dataSource());

    assertThrows(JdbcException.class, () -> transactions.inTransaction(() -> "first"));
    jdbc.restoreFailure = null;

    assertEquals("second", transactions.inTransaction(() -> "second"));
    assertEquals(2, jdbc.opens.get(), "A new top-level transaction must obtain a connection");
    assertEquals(2, jdbc.commits.get());
    assertEquals(2, jdbc.closes.get());
  }

  private static final class StubJdbc {
    final AtomicInteger opens = new AtomicInteger();
    final AtomicInteger commits = new AtomicInteger();
    final AtomicInteger rollbacks = new AtomicInteger();
    final AtomicInteger closes = new AtomicInteger();
    SQLException commitFailure;
    SQLException rollbackFailure;
    SQLException restoreFailure;
    SQLException closeFailure;
    boolean autoCommit = true;

    DataSource dataSource() {
      return (DataSource) Proxy.newProxyInstance(DataSource.class.getClassLoader(),
          new Class<?>[]{DataSource.class}, (proxy, method, args) -> {
            if (method.getName().equals("getConnection")) {
              opens.incrementAndGet();
              return connection();
            }
            throw new AssertionError("Unexpected DataSource call: " + method);
          });
    }

    Connection connection() {
      return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
          new Class<?>[]{Connection.class}, (proxy, method, args) -> {
            switch (method.getName()) {
              case "getAutoCommit" -> { return autoCommit; }
              case "setAutoCommit" -> {
                boolean next = (Boolean) args[0];
                if (next && restoreFailure != null) {
                  throw restoreFailure;
                }
                autoCommit = next;
                return null;
              }
              case "commit" -> {
                commits.incrementAndGet();
                if (commitFailure != null) throw commitFailure;
                return null;
              }
              case "rollback" -> {
                rollbacks.incrementAndGet();
                if (rollbackFailure != null) throw rollbackFailure;
                return null;
              }
              case "close" -> {
                closes.incrementAndGet();
                if (closeFailure != null) throw closeFailure;
                return null;
              }
              default -> throw new AssertionError("Unexpected Connection call: " + method);
            }
          });
    }
  }
}
