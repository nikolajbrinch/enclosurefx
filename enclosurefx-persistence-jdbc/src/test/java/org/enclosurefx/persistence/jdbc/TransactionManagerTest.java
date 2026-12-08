package org.enclosurefx.persistence.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;

final class TransactionManagerTest {

  @Test
  void originalWorkFailureSurvivesRollbackRestoreAndCloseFailures() {
    var jdbc = new ConnectionFixture();
    jdbc.rollbackFailure = new SQLException("rollback");
    jdbc.restoreFailure = new SQLException("restore");
    jdbc.closeFailure = new SQLException("close");
    var transactions = new TransactionManager(jdbc.dataSource());
    var original = new IllegalArgumentException("work");

    var failure = assertThrows(IllegalArgumentException.class,
        () -> transactions.inTransaction(() -> { throw original; }));

    assertSame(original, failure);
    assertEquals(List.of("rollback", "restore", "close"),
        messages(failure.getSuppressed()));
    assertEquals(List.of("getAutoCommit", "setAutoCommit(false)", "rollback",
        "setAutoCommit(true)", "close"), jdbc.events);
    assertThreadLocalCleared(transactions, jdbc);
  }

  @Test
  void commitFailureStaysPrimaryWithRollbackAndRestoreSuppressed() {
    var jdbc = new ConnectionFixture();
    jdbc.commitFailure = new SQLException("commit");
    jdbc.rollbackFailure = new SQLException("rollback");
    jdbc.restoreFailure = new SQLException("restore");
    var transactions = new TransactionManager(jdbc.dataSource());

    var failure = assertThrows(JdbcException.class,
        () -> transactions.inTransaction(() -> "completed work"));

    assertEquals("Transaction failed", failure.getMessage());
    assertSame(jdbc.commitFailure, failure.getCause());
    assertEquals(List.of("rollback", "restore"), messages(failure.getCause().getSuppressed()));
    assertTrue(jdbc.events.contains("rollback"));
    assertThreadLocalCleared(transactions, jdbc);
  }

  @Test
  void restoreFailureAfterCommitReturnsResultWithoutRollback() {
    var jdbc = new ConnectionFixture();
    jdbc.restoreFailure = new SQLException("restore");
    var transactions = new TransactionManager(jdbc.dataSource());

    assertEquals("committed work", transactions.inTransaction(() -> "committed work"));
    assertEquals(1, jdbc.commits.get());
    assertFalse(jdbc.events.contains("rollback"), "Committed work must not be rolled back");
    assertTrue(jdbc.events.contains("setAutoCommit(true)"));
    assertThreadLocalCleared(transactions, jdbc);
  }

  @Test
  void closeFailureAfterCommitReturnsResultWithoutRollback() {
    var jdbc = new ConnectionFixture();
    jdbc.closeFailure = new SQLException("close");
    var transactions = new TransactionManager(jdbc.dataSource());

    assertEquals("committed work", transactions.inTransaction(() -> "committed work"));
    assertEquals(1, jdbc.commits.get());
    assertFalse(jdbc.events.contains("rollback"), "Committed work must not be rolled back");
    assertThreadLocalCleared(transactions, jdbc);
  }

  @Test
  void simultaneousRestoreAndCloseFailuresAfterCommitReturnResult() {
    var jdbc = new ConnectionFixture();
    jdbc.restoreFailure = new SQLException("restore");
    jdbc.closeFailure = new SQLException("close");
    var transactions = new TransactionManager(jdbc.dataSource());

    assertEquals("committed work", transactions.inTransaction(() -> "committed work"));
    assertEquals(1, jdbc.commits.get());
    assertFalse(jdbc.events.contains("rollback"));
    assertEquals(List.of("getAutoCommit", "setAutoCommit(false)", "commit",
        "setAutoCommit(true)", "close"), jdbc.events);
    assertThreadLocalCleared(transactions, jdbc);
  }

  @Test
  void checkedWorkFailurePreservesPrimaryAndSuppressedFailures() {
    var jdbc = new ConnectionFixture();
    jdbc.rollbackFailure = new SQLException("rollback");
    jdbc.restoreFailure = new SQLException("restore");
    var transactions = new TransactionManager(jdbc.dataSource());
    var primary = new Exception("checked work");

    var failure = assertThrows(JdbcException.class,
        () -> transactions.inTransaction(() -> { throw primary; }));
    assertSame(primary, failure.getCause());
    assertEquals(List.of("rollback", "restore"), messages(primary.getSuppressed()));
    assertThreadLocalCleared(transactions, jdbc);
  }

  @Test
  void closeFailureDuringWorkFailureDoesNotMaskPrimary() {
    var jdbc = new ConnectionFixture();
    jdbc.closeFailure = new SQLException("close");
    var transactions = new TransactionManager(jdbc.dataSource());
    var primary = new IllegalArgumentException("work");

    var failure = assertThrows(IllegalArgumentException.class,
        () -> transactions.inTransaction(() -> { throw primary; }));
    assertSame(primary, failure);
    assertEquals(List.of("close"), messages(failure.getSuppressed()));
    assertThreadLocalCleared(transactions, jdbc);
  }

  @Test
  void workErrorIsNotWrappedAndDatabaseFailuresAreSuppressed() {
    var jdbc = new ConnectionFixture();
    jdbc.rollbackFailure = new SQLException("rollback");
    jdbc.restoreFailure = new SQLException("restore");
    var transactions = new TransactionManager(jdbc.dataSource());
    var original = new AssertionError("work");

    var failure = assertThrows(AssertionError.class,
        () -> transactions.inTransaction(() -> { throw original; }));

    assertSame(original, failure);
    assertEquals(List.of("rollback", "restore"), messages(failure.getSuppressed()));
    assertThreadLocalCleared(transactions, jdbc);
  }

  @Test
  void nestedTransactionUsesSameConnectionWithoutExtraCommitOrClose() {
    var jdbc = new ConnectionFixture();
    var transactions = new TransactionManager(jdbc.dataSource());

    var result = transactions.inTransaction(() ->
        transactions.inTransaction(() -> "nested"));

    assertEquals("nested", result);
    assertEquals(1, jdbc.opens.get());
    assertEquals(1, jdbc.commits.get());
    assertEquals(List.of("getAutoCommit", "setAutoCommit(false)", "commit",
        "setAutoCommit(true)", "close"), jdbc.events);
  }

  private static List<String> messages(Throwable[] failures) {
    var messages = new ArrayList<String>();
    for (var failure : failures) {
      messages.add(failure.getMessage());
    }
    return messages;
  }

  private static void assertThreadLocalCleared(TransactionManager transactions,
      ConnectionFixture jdbc) {
    // The follow-up connection is intentionally healthy: this assertion checks
    // transaction scope, not the previous connection's injected close failure.
    jdbc.closeFailure = null;
    jdbc.restoreFailure = null;
    try {
      transactions.withConnection(connection -> {
        assertTrue(connection != null);
        return null;
      });
    } catch (SQLException failure) {
      throw new AssertionError(failure);
    }
    assertEquals(2, jdbc.opens.get(),
        "A later operation must acquire a new connection, not reuse the completed transaction");
  }

  private static final class ConnectionFixture {
    final List<String> events = new ArrayList<>();
    final AtomicInteger opens = new AtomicInteger();
    final AtomicInteger commits = new AtomicInteger();
    SQLException commitFailure;
    SQLException rollbackFailure;
    SQLException restoreFailure;
    SQLException closeFailure;

    DataSource dataSource() {
      return (DataSource) Proxy.newProxyInstance(DataSource.class.getClassLoader(),
          new Class<?>[]{DataSource.class}, (proxy, method, args) -> {
            if (method.getName().equals("getConnection")) {
              opens.incrementAndGet();
              return connection();
            }
            throw new UnsupportedOperationException(method.getName());
          });
    }

    private Connection connection() {
      return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
          new Class<?>[]{Connection.class}, (proxy, method, args) -> {
            switch (method.getName()) {
              case "getAutoCommit" -> {
                events.add("getAutoCommit");
                return true;
              }
              case "setAutoCommit" -> {
                boolean value = (boolean) args[0];
                events.add("setAutoCommit(" + value + ")");
                if (value && restoreFailure != null) {
                  throw restoreFailure;
                }
                return null;
              }
              case "commit" -> {
                events.add("commit");
                commits.incrementAndGet();
                if (commitFailure != null) {
                  throw commitFailure;
                }
                return null;
              }
              case "rollback" -> {
                events.add("rollback");
                if (rollbackFailure != null) {
                  throw rollbackFailure;
                }
                return null;
              }
              case "close" -> {
                events.add("close");
                if (closeFailure != null) {
                  throw closeFailure;
                }
                return null;
              }
              default -> throw new UnsupportedOperationException(method.getName());
            }
          });
    }
  }
}
