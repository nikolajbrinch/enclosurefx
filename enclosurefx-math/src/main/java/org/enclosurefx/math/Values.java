package org.enclosurefx.math;

import java.math.BigDecimal;

public final class Values {

  public static final Value ZERO = Rational.ZERO;
  public static final Value ONE = Rational.ONE;
  public static final Value TWO = Rational.TWO;
  public static final Value PI = Pi.INSTANCE;
  public static final Value E = org.enclosurefx.math.E.INSTANCE;

  private Values() {
  }

  public static Rational of(long value) {
    return Rational.of(value);
  }

  public static Rational fraction(long n, long d) {
    return Rational.of(n, d);
  }

  public static DecimalLiteral decimal(String value) {
    return DecimalLiteral.of(value);
  }

  public static DecimalLiteral decimal(BigDecimal value) {
    return DecimalLiteral.of(value);
  }
}
