package org.enclosurefx.math.fast;

public interface FastInteger<T extends FastInteger<T>> extends Comparable<T>{

  T add(T other);

  T subtract(T other);

  T multiply(T other);

  T divide(T other);

  T abs();

  T negate();

  T pow(int exponent);

  T pow(T exponent);

  int compareTo(T other);

  boolean isZero();

  boolean isNegative();

  default long toLongValue() {
    return Long.parseLong(toPlainString());
  }

  String toPlainString();
}
