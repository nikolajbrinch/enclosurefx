package org.enclosurefx.math.fast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.nio.ByteBuffer;
import org.junit.jupiter.api.Test;

class Integer256Test {

  @Test
  void shouldWidenPositiveInteger128() {
    assertEquals(
        BigInteger.valueOf(42),
        toBigInteger(Integer256.create(Integer128.create(42)))
    );
  }

  @Test
  void shouldSignExtendNegativeInteger128() {
    assertEquals(
        BigInteger.valueOf(-42),
        toBigInteger(Integer256.create(Integer128.create(-42)))
    );
  }

  @Test
  void shouldMultiplySimpleValues() {
    assertProduct("0", "0");
    assertProduct("1", "1");
    assertProduct("2", "3");
    assertProduct("123456789", "987654321");
  }

  @Test
  void shouldMultiplySignedValues() {
    assertProduct("-1", "1");
    assertProduct("1", "-1");
    assertProduct("-1", "-1");

    assertProduct(
        "-12345678901234567890",
        "9876543210987654321"
    );

    assertProduct(
        "12345678901234567890",
        "-9876543210987654321"
    );

    assertProduct(
        "-12345678901234567890",
        "-9876543210987654321"
    );
  }

  @Test
  void shouldMultiplyAcross64BitBoundary() {
    assertProduct(
        "18446744073709551615",
        "18446744073709551615"
    );

    assertProduct(
        "18446744073709551616",
        "18446744073709551616"
    );
  }

  @Test
  void shouldMultiplyMaximumValues() {
    assertProduct(
        "170141183460469231731687303715884105727",
        "170141183460469231731687303715884105727"
    );
  }

  @Test
  void shouldMultiplyMinimumValues() {
    assertProduct(
        "-170141183460469231731687303715884105728",
        "-170141183460469231731687303715884105728"
    );
  }

  @Test
  void shouldMultiplyMinimumByMaximum() {
    assertProduct(
        "-170141183460469231731687303715884105728",
        "170141183460469231731687303715884105727"
    );
  }

  @Test
  void shouldMultiplyMinimumByMinusOne() {
    assertProduct(
        "-170141183460469231731687303715884105728",
        "-1"
    );
  }

  @Test
  void shouldAccumulateSignedWideProductsExactly() {
    var left = Integer256.multiply(
        Integer128.create("123456789012345678901234567890"),
        Integer128.create("-45678901234567890123456789"));
    var right = Integer256.multiply(
        Integer128.create("-98765432109876543210987654"),
        Integer128.create("23456789012345678901234567"));

    var exactLeft = toBigInteger(left);
    var exactRight = toBigInteger(right);
    assertEquals(exactLeft.add(exactRight), toBigInteger(left.add(right)));
    assertEquals(exactLeft.subtract(exactRight), toBigInteger(left.subtract(right)));
  }

  @Test
  void shouldCarryAcrossAllWideWordsWhenAccumulating() {
    var left = fromBigInteger(BigInteger.ONE.shiftLeft(192).subtract(BigInteger.ONE));
    var right = fromBigInteger(BigInteger.ONE);
    assertEquals(BigInteger.ONE.shiftLeft(192), toBigInteger(left.add(right)));

    var negative = fromBigInteger(BigInteger.ONE.shiftLeft(200).negate());
    assertEquals(BigInteger.ONE.shiftLeft(200).negate().add(BigInteger.valueOf(42)),
        toBigInteger(negative.add(fromBigInteger(BigInteger.valueOf(42)))));
  }

  @Test
  void shouldRejectSignedAccumulatorOverflow() {
    var max = fromBigInteger(BigInteger.ONE.shiftLeft(255).subtract(BigInteger.ONE));
    assertThrows(ArithmeticException.class, () -> max.add(Integer256.ONE));
    var min = fromBigInteger(BigInteger.ONE.shiftLeft(255).negate());
    assertThrows(ArithmeticException.class, () -> min.subtract(Integer256.ONE));
  }

  @Test
  void shouldNegate() {
    var value =
        Integer256.multiply(
            Integer128.create("12345678901234567890"),
            Integer128.create("9876543210987654321")
        );

    assertEquals(
        toBigInteger(value).negate(),
        toBigInteger(value.negate())
    );
  }

  @Test
  void shouldReportZeroAndSign() {
    assertTrue(Integer256.ZERO.isZero());
    assertFalse(Integer256.ONE.isZero());

    assertFalse(Integer256.ZERO.isNegative());
    assertFalse(Integer256.ONE.isNegative());

    var negative =
        Integer256.multiply(
            Integer128.create(-2),
            Integer128.create(3)
        );

    assertTrue(negative.isNegative());
  }

  private static void assertProduct(
      String left,
      String right) {

    var expected =
        new BigInteger(left)
            .multiply(new BigInteger(right));

    var actual =
        Integer256.multiply(
            Integer128.create(left),
            Integer128.create(right)
        );

    assertEquals(
        expected,
        toBigInteger(actual),
        left + " * " + right
    );
  }

  private static BigInteger toBigInteger(
      Integer256 value) {

    byte[] bytes =
        ByteBuffer.allocate(32)
            .putLong(value.highHigh())
            .putLong(value.highLow())
            .putLong(value.lowHigh())
            .putLong(value.lowLow())
            .array();

    return new BigInteger(bytes);
  }

  @Test
  void shouldDivideSimpleValues() {
    assertDivision("6", "3");
    assertDivision("7", "3");
    assertDivision("100", "7");
    assertDivision("123456789", "12345");
  }

  @Test
  void shouldDivideLargeValues() {
    assertDivision(
        "340282366920938463463374607431768211455",
        "170141183460469231731687303715884105727"
    );

    assertDivision(
        "12345678901234567890123456789012345678901234567890",
        "98765432109876543210987654321"
    );
  }

  @Test
  void shouldDivideByOne() {
    assertDivision(
        "170141183460469231731687303715884105727",
        "1"
    );
  }

  @Test
  void shouldRejectDivisionByZero() {
    assertThrows(
        ArithmeticException.class,
        () -> Integer256.ONE.divideAndRemainder(Integer128.ZERO)
    );
  }

  private static void assertDivision(
      String dividend,
      String divisor) {

    BigInteger expectedDividend = new BigInteger(dividend);
    BigInteger expectedDivisor = new BigInteger(divisor);

    BigInteger[] expected =
        expectedDividend.divideAndRemainder(expectedDivisor);

    Integer256 actualDividend =
        fromBigInteger(expectedDividend);

    Integer256.DivRem actual =
        actualDividend.divideAndRemainder(
            Integer128.create(divisor)
        );

    assertEquals(
        expected[0],
        toBigInteger(actual.quotient()),
        "quotient: " + dividend + " / " + divisor
    );

    assertEquals(
        expected[1],
        new BigInteger(actual.remainder().toPlainString()),
        "remainder: " + dividend + " / " + divisor
    );
  }

  @Test
  void shouldReturnCorrectRemainder() {
    Integer256.DivRem result =
        Integer256.create(Integer128.create("38"))
            .divideAndRemainder(Integer128.create("3"));

    assertEquals(
        BigInteger.valueOf(12),
        toBigInteger(result.quotient())
    );

    assertEquals(
        "2",
        result.remainder().toPlainString()
    );
  }

  private static Integer256 fromBigInteger(BigInteger value) {
    byte[] source = value.toByteArray();
    byte[] bytes = new byte[32];
    java.util.Arrays.fill(bytes, value.signum() < 0 ? (byte) -1 : (byte) 0);

    int length = Math.min(source.length, 32);

    System.arraycopy(
        source,
        source.length - length,
        bytes,
        32 - length,
        length
    );

    ByteBuffer buffer = ByteBuffer.wrap(bytes);

    return new Integer256(
        buffer.getLong(),
        buffer.getLong(),
        buffer.getLong(),
        buffer.getLong()
    );
  }
}
