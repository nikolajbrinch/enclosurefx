package org.enclosurefx.math.fast;

public interface FastComplex<V extends FastDecimal<V>, T extends FastComplex<V, T>> {

  T add(T other);

  T subtract(T other);

  T multiply(T other);

  T divide(T other);

  T negate();

  T conjugate();

  V abs();

  V real();

  V imaginary();

  boolean isZero();

}
