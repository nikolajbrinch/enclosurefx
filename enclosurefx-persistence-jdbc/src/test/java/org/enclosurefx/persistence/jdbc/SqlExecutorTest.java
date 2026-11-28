package org.enclosurefx.persistence.jdbc;

import static org.junit.jupiter.api.Assertions.*;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;

class SqlExecutorTest {
  private DataSource dataSource() {
    String url = "jdbc:hsqldb:mem:jdbc_" + UUID.randomUUID().toString().replace("-", "");
    return new DataSource() {
      @Override public java.sql.Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, "SA", "");
      }
      @Override public java.sql.Connection getConnection(String username, String password) throws SQLException {
        return DriverManager.getConnection(url, username, password);
      }
      @Override public java.io.PrintWriter getLogWriter() { return null; }
      @Override public void setLogWriter(java.io.PrintWriter out) {}
      @Override public void setLoginTimeout(int seconds) {}
      @Override public int getLoginTimeout() { return 0; }
      @Override public java.util.logging.Logger getParentLogger() { return java.util.logging.Logger.getGlobal(); }
      @Override public <T> T unwrap(Class<T> iface) throws SQLException { throw new SQLException("Unsupported"); }
      @Override public boolean isWrapperFor(Class<?> iface) { return false; }
    };
  }

  @Test void batchesWithinTransaction() {
    var transactions = new TransactionManager(dataSource());
    var sql = new SqlExecutor(transactions);
    sql.update("CREATE TABLE ITEMS (ID INTEGER PRIMARY KEY)", StatementBinder.none());
    transactions.inTransaction(() -> {
      sql.batch("INSERT INTO ITEMS (ID) VALUES (?)", List.of(
          (StatementBinder) s -> s.setInt(1, 1),
          (StatementBinder) s -> s.setInt(1, 2)));
    });
    assertEquals(List.of(1, 2), sql.query("SELECT ID FROM ITEMS ORDER BY ID", rs -> rs.getInt(1)));
  }

  @Test void rollsBackFailedTransaction() {
    var transactions = new TransactionManager(dataSource());
    var sql = new SqlExecutor(transactions);
    sql.update("CREATE TABLE ITEMS (ID INTEGER PRIMARY KEY)", StatementBinder.none());
    assertThrows(IllegalStateException.class, () -> transactions.inTransaction(() -> {
      sql.update("INSERT INTO ITEMS (ID) VALUES (?)", s -> s.setInt(1, 3));
      throw new IllegalStateException("abort");
    }));
    assertEquals(List.of(), sql.query("SELECT ID FROM ITEMS", rs -> rs.getInt(1)));
  }
}
