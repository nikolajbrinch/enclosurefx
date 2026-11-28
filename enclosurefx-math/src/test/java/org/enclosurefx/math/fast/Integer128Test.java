package org.enclosurefx.math.fast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;

class Integer128Test {

  @Test
  void shouldCreateFromLong() {
    assertEquals("0", Integer128.create(0).toPlainString());
    assertEquals("1", Integer128.create(1).toPlainString());
    assertEquals("-1", Integer128.create(-1).toPlainString());
    assertEquals(
        Long.toString(Long.MAX_VALUE),
        Integer128.create(Long.MAX_VALUE).toPlainString()
    );
    assertEquals(
        Long.toString(Long.MIN_VALUE),
        Integer128.create(Long.MIN_VALUE).toPlainString()
    );
  }

  @Test
  void shouldParseDecimalStrings() {
    assertEquals("0", Integer128.create("0").toPlainString());
    assertEquals("123456789", Integer128.create("123456789").toPlainString());
    assertEquals("-123456789", Integer128.create("-123456789").toPlainString());

    assertEquals(
        "170141183460469231731687303715884105727",
        Integer128.create("170141183460469231731687303715884105727").toPlainString()
    );

    assertEquals(
        "-170141183460469231731687303715884105728",
        Integer128.create("-170141183460469231731687303715884105728").toPlainString()
    );
  }

  @Test
  void shouldAdd() {
    assertOperation(
        "12345678901234567890",
        "9876543210987654321",
        Operation.ADD
    );

    assertOperation(
        "18446744073709551615",
        "1",
        Operation.ADD
    );

    assertOperation(
        "-12345678901234567890",
        "9876543210987654321",
        Operation.ADD
    );
  }

  @Test
  void shouldSubtract() {
    assertOperation(
        "12345678901234567890",
        "9876543210987654321",
        Operation.SUBTRACT
    );

    assertOperation(
        "18446744073709551616",
        "1",
        Operation.SUBTRACT
    );

    assertOperation(
        "-12345678901234567890",
        "9876543210987654321",
        Operation.SUBTRACT
    );
  }

  @Test
  void shouldMultiplyWhenResultFits128Bits() {
    assertOperation(
        "123456789012345",
        "987654321",
        Operation.MULTIPLY
    );

    assertOperation(
        "-123456789012345",
        "987654321",
        Operation.MULTIPLY
    );

    assertOperation(
        "-123456789012345",
        "-987654321",
        Operation.MULTIPLY
    );
  }

  @Test
  void shouldDivide() {
    assertOperation(
        "123456789012345678901234567890",
        "123456789",
        Operation.DIVIDE
    );

    assertOperation(
        "-123456789012345678901234567890",
        "123456789",
        Operation.DIVIDE
    );

    assertOperation(
        "123456789012345678901234567890",
        "-123456789",
        Operation.DIVIDE
    );
  }

  @Test
  void shouldRejectDivisionByZero() {
    assertThrows(
        ArithmeticException.class,
        () -> Integer128.ONE.divide(Integer128.ZERO)
    );
  }

  @Test
  void shouldNegate() {
    assertEquals(
        "-12345678901234567890",
        Integer128.create("12345678901234567890")
            .negate()
            .toPlainString()
    );

    assertEquals(
        "12345678901234567890",
        Integer128.create("-12345678901234567890")
            .negate()
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateAbsoluteValue() {
    assertEquals(
        "123456789",
        Integer128.create("-123456789").abs().toPlainString()
    );

    assertEquals(
        "123456789",
        Integer128.create("123456789").abs().toPlainString()
    );
  }

  @Test
  void shouldCalculateIntegerPower() {
    assertEquals(
        "1024",
        Integer128.create(2).pow(10).toPlainString()
    );

    assertEquals(
        "1",
        Integer128.create(123).pow(0).toPlainString()
    );

    assertEquals(
        "-8",
        Integer128.create(-2).pow(3).toPlainString()
    );
  }

  @Test
  void shouldCompareSignedValues() {
    assertTrue(Integer128.create(-2).compareTo(Integer128.create(-1)) < 0);
    assertTrue(Integer128.create(-1).compareTo(Integer128.ZERO) < 0);
    assertEquals(0, Integer128.create(42).compareTo(Integer128.create(42)));
    assertTrue(Integer128.create(43).compareTo(Integer128.create(42)) > 0);

    assertTrue(Integer128.MIN_VALUE.compareTo(Integer128.MAX_VALUE) < 0);
  }

  @Test
  void shouldReportSignAndZero() {
    assertTrue(Integer128.ZERO.isZero());
    assertFalse(Integer128.ONE.isZero());

    assertTrue(Integer128.MINUS_ONE.isNegative());
    assertFalse(Integer128.ZERO.isNegative());
    assertFalse(Integer128.ONE.isNegative());
  }

  private static void assertOperation(
      String left,
      String right,
      Operation operation) {

    var a = Integer128.create(left);
    var b = Integer128.create(right);

    var expected = switch (operation) {
      case ADD -> new BigInteger(left).add(new BigInteger(right));
      case SUBTRACT -> new BigInteger(left).subtract(new BigInteger(right));
      case MULTIPLY -> new BigInteger(left).multiply(new BigInteger(right));
      case DIVIDE -> new BigInteger(left).divide(new BigInteger(right));
    };

    var actual = switch (operation) {
      case ADD -> a.add(b);
      case SUBTRACT -> a.subtract(b);
      case MULTIPLY -> a.multiply(b);
      case DIVIDE -> a.divide(b);
    };

    assertEquals(expected.toString(), actual.toPlainString());
  }

  private enum Operation {
    ADD,
    SUBTRACT,
    MULTIPLY,
    DIVIDE
  }
}
