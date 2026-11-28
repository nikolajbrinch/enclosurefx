package org.enclosurefx.math.fast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class Complex128Test {

  private static final int SCALE = 10;

  @Test
  void shouldAdd() {
    var left = complex("1.5", "2.5");
    var right = complex("3.0", "-4.0");

    var result = left.add(right);

    assertDecimal("4.5000000000", result.real());
    assertDecimal("-1.5000000000", result.imaginary());
  }

  @Test
  void shouldSubtract() {
    var left = complex("5", "7");
    var right = complex("2", "3");

    var result = left.subtract(right);

    assertDecimal("3.0000000000", result.real());
    assertDecimal("4.0000000000", result.imaginary());
  }

  @Test
  void shouldMultiply() {
    var left = complex("1", "2");
    var right = complex("3", "4");

    var result = left.multiply(right);

    // (1 + 2i)(3 + 4i) = -5 + 10i
    assertNumeric("-5", result.real());
    assertNumeric("10", result.imaginary());
  }

  @Test
  void shouldNegate() {
    var result =
        complex("1.5", "-2.5").negate();

    assertDecimal("-1.5000000000", result.real());
    assertDecimal("2.5000000000", result.imaginary());
  }

  @Test
  void shouldConjugate() {
    var result =
        complex("1.5", "-2.5").conjugate();

    assertDecimal("1.5000000000", result.real());
    assertDecimal("2.5000000000", result.imaginary());
  }

  @Test
  void shouldReportZero() {
    assertTrue(complex("0", "0").isZero());
    assertFalse(complex("1", "0").isZero());
    assertFalse(complex("0", "1").isZero());
  }

  @Test
  void shouldDivide() {
    var left = complex("1", "2");
    var right = complex("3", "4");

    var result = left.divide(right);

    // (1 + 2i) / (3 + 4i) = 0.44 + 0.08i
    assertNumeric("0.44", result.real());
    assertNumeric("0.08", result.imaginary());
  }

  @Test
  void shouldCalculateMagnitude() {
    var value = complex("3", "4");

    assertNumeric("5", value.abs());
  }

  @Test
  void shouldRejectDivisionByZero() {
    var value = complex("1", "2");

    assertThrows(
        ArithmeticException.class,
        () -> value.divide(complex("0", "0"))
    );
  }

  private static Complex128 complex(
      String real,
      String imaginary) {

    return new Complex128(
        Decimal128.create(real, SCALE),
        Decimal128.create(imaginary, SCALE)
    );
  }

  private static void assertDecimal(
      String expected,
      Decimal128 actual) {

    assertEquals(expected, actual.toPlainString());
  }

  /*
   * Multiplication currently increases Decimal128 scale,
   * so compare numeric values rather than representation.
   */
  private static void assertNumeric(
      String expected,
      Decimal128 actual) {

    var expectedValue =
        Decimal128.create(expected, actual.scale());

    assertEquals(
        0,
        expectedValue.compareTo(actual),
        () -> "Expected " + expected
            + " but was " + actual.toPlainString()
    );
  }
}
