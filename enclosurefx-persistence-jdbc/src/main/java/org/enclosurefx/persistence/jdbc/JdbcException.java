package org.enclosurefx.persistence.jdbc;

public final class JdbcException extends RuntimeException {
  public JdbcException(String message, Throwable cause) {
    super(message, cause);
  }
}
