package org.enclosurefx.math;

import java.math.BigInteger;

public final class Math {

  public static final Rational ZERO = Rational.ZERO;
  public static final Rational ONE = Rational.ONE;
  public static final Rational TWO = Rational.TWO;

  public static final Pi PI = Pi.INSTANCE;
  public static final E E = org.enclosurefx.math.E.INSTANCE;

  private Math() {
  }

  public static Rational value(long value) {
    return Rational.of(value);
  }

  public static Rational fraction(
      long numerator,
      long denominator
  ) {
    return Rational.of(numerator, denominator);
  }

  public static Rational fraction(
      BigInteger numerator,
      BigInteger denominator
  ) {
    return Rational.of(numerator, denominator);
  }

  public static DecimalLiteral decimal(String value) {
    return DecimalLiteral.of(value);
  }

  public static Value add(Value left, Value right) {
    return new Addition(left, right);
  }

  public static Value subtract(Value left, Value right) {
    return new Subtraction(left, right);
  }

  public static Value multiply(Value left, Value right) {
    return new Multiplication(left, right);
  }

  public static Value divide(Value numerator, Value denominator) {
    return new Division(numerator, denominator);
  }

  public static Value power(Value base, Value exponent) {
    return new Power(base, exponent);
  }

  public static Value power(Value base, long exponent) {
    return power(base, value(exponent));
  }

  public static Value sqrt(Value argument) {
    return new SquareRoot(argument);
  }

  public static Value log(Value argument, Value base) {
    return new Log(argument, base);
  }

  public static Value ln(Value argument) {
    return log(argument, E);
  }

  public static Value log10(Value argument) {
    return log(argument, value(10));
  }
}
