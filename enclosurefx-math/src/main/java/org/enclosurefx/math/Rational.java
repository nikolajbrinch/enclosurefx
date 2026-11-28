package org.enclosurefx.math;

import java.math.BigInteger;
import java.util.Objects;

public record Rational(
    BigInteger numerator,
    BigInteger denominator
) implements Value {

  public static final Rational ZERO = Rational.of(0);
  public static final Rational ONE = Rational.of(1);
  public static final Rational TWO = Rational.of(2);

  public Rational {
    Objects.requireNonNull(numerator);
    Objects.requireNonNull(denominator);

    if (denominator.signum() == 0) {
      throw new IllegalArgumentException(
          "Denominator must not be zero"
      );
    }

    if (denominator.signum() < 0) {
      numerator = numerator.negate();
      denominator = denominator.negate();
    }

    var gcd = numerator.gcd(denominator);

    numerator = numerator.divide(gcd);
    denominator = denominator.divide(gcd);
  }

  public static Rational of(long value) {
    return new Rational(
        BigInteger.valueOf(value),
        BigInteger.ONE
    );
  }

  public static Rational of(long numerator, long denominator) {
    return new Rational(
        BigInteger.valueOf(numerator),
        BigInteger.valueOf(denominator)
    );
  }

  public static Rational of(
      BigInteger numerator,
      BigInteger denominator
  ) {
    return new Rational(numerator, denominator);
  }
}
