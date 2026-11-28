package org.enclosurefx.math;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;

class RationalTest {

  @Test
  void reducesFraction() {
    var value = new Rational(
        BigInteger.valueOf(2),
        BigInteger.valueOf(4)
    );

    assertEquals(BigInteger.ONE, value.numerator());
    assertEquals(BigInteger.valueOf(2), value.denominator());
  }

  @Test
  void normalizesNegativeDenominator() {
    var value = new Rational(
        BigInteger.ONE,
        BigInteger.valueOf(-2)
    );

    assertEquals(BigInteger.valueOf(-1), value.numerator());
    assertEquals(BigInteger.valueOf(2), value.denominator());
  }

  @Test
  void normalizesDoubleNegative() {
    var value = new Rational(
        BigInteger.valueOf(-1),
        BigInteger.valueOf(-2)
    );

    assertEquals(BigInteger.ONE, value.numerator());
    assertEquals(BigInteger.valueOf(2), value.denominator());
  }

  @Test
  void normalizesZero() {
    var value = new Rational(
        BigInteger.ZERO,
        BigInteger.valueOf(42)
    );

    assertEquals(BigInteger.ZERO, value.numerator());
    assertEquals(BigInteger.ONE, value.denominator());
  }

  @Test
  void rejectsZeroDenominator() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new Rational(
            BigInteger.ONE,
            BigInteger.ZERO
        )
    );
  }

  @Test
  void createsIntegerUsingFactory() {
    assertEquals(
        new Rational(
            BigInteger.valueOf(7),
            BigInteger.ONE
        ),
        Rational.of(7)
    );
  }

  @Test
  void createsFractionUsingFactory() {
    assertEquals(
        new Rational(
            BigInteger.ONE,
            BigInteger.valueOf(2)
        ),
        Rational.of(2, 4)
    );
  }
}
