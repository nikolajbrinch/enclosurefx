package org.enclosurefx.math.fast;

public interface FastDecimal<T extends FastDecimal<T>> extends Comparable<T> {

  T add(T other);

  T subtract(T other);

  T multiply(T other);

  T divide(T other);

  T negate();

  T abs();

  T pow(int exponent);

  T pow(T exponent);

  T sqrt();

  T root(int degree);

  T ln();

  T log10();

  T log(T base);

  T exp();

  T atan();

  T atan2(T y);

  boolean isZero();

  boolean isNegative();

  int compareTo(T other);

  default double toDoubleValue() {
    return Double.parseDouble(toPlainString());
  }

  String toPlainString();
}
