package org.enclosurefx.math.fast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class Decimal128Test {

  private static final int SCALE = 20;

  @Test
  void rejectsSignedOverflowInArithmeticAndScaleChanges() {
    var maximum = new Decimal128(Integer128.MAX_VALUE, 0);
    var minimum = new Decimal128(Integer128.MIN_VALUE, 0);
    var one = Decimal128.create("1", 0);
    assertThrows(ArithmeticException.class, () -> maximum.add(one));
    assertThrows(ArithmeticException.class, () -> minimum.subtract(one));
    assertThrows(ArithmeticException.class, minimum::negate);
    assertThrows(ArithmeticException.class, minimum::abs);
    assertThrows(ArithmeticException.class, () -> maximum.withScale(1));
    assertThrows(ArithmeticException.class,
        () -> Decimal128.create("170141183460469231731687303715884105728", 0));
    assertEquals(Integer128.MIN_VALUE,
        Decimal128.create("-170141183460469231731687303715884105728", 0).unscaled());
    assertThrows(ArithmeticException.class,
        () -> Decimal128.create("-170141183460469231731687303715884105729", 0));
  }

  @Test
  void comparisonsAcrossScalesDoNotOverflow() {
    var maximum = new Decimal128(Integer128.MAX_VALUE, 0);
    var minimum = new Decimal128(Integer128.MIN_VALUE, 0);
    var sameMaximumAtScaleOne = new Decimal128(Integer128.MAX_VALUE, 1);
    assertTrue(maximum.compareTo(sameMaximumAtScaleOne) > 0);
    assertTrue(minimum.compareTo(sameMaximumAtScaleOne) < 0);
    assertTrue(Decimal128.create("1", 0)
        .compareTo(Decimal128.create("1.00000000000000000000", 20)) == 0);
    assertTrue(Decimal128.create("0.00000000000000000001", 20)
        .compareTo(Decimal128.create("0.0000000000000000000000000000000001", 34)) > 0);
  }

  @Test
  void fusedArithmeticPreservesSignedMinimum() {
    var minimum = new Decimal128(Integer128.MIN_VALUE, 0);
    var one = Decimal128.create("1", 0);
    var zero = Decimal128.create("0", 0);
    assertEquals(minimum, Decimal128.fma(minimum, one, zero));
    assertEquals(minimum, Decimal128.productSum(minimum, one, zero, one));
    assertThrows(ArithmeticException.class,
        () -> Decimal128.fma(minimum, one, Decimal128.create("-1", 0)));
  }

  @Test
  void atanReducesNearUnityAndAtan2AvoidsOverflow() {
    var nearOne = Decimal128.create("0.99999999999999999999", SCALE);
    var quarterPi = Decimal128.pi(SCALE).divide(Decimal128.create("4", SCALE));
    var atan = nearOne.atan();
    assertTrue(atan.subtract(quarterPi).abs()
        .compareTo(Decimal128.create("0.00000000000000000002", SCALE)) <= 0);

    var x = Decimal128.create("0.00000000000000000001", SCALE);
    var y = Decimal128.create("1000000", SCALE);
    var angle = x.atan2(y);
    var halfPi = Decimal128.pi(SCALE).divide(Decimal128.create("2", SCALE));
    assertTrue(angle.subtract(halfPi).abs()
        .compareTo(Decimal128.create("0.00000000000000000001", SCALE)) <= 0);
  }

  @Test
  void shouldParseMoreDigitsThanInteger128CanHold() {
    assertEquals(
        "2.30258509299404568402",
        Decimal128.create(
            "2.30258509299404568401799145468436420760110148862877",
            20
        ).toPlainString()
    );
  }

  @Test
  void shouldCreateDecimal() {
    assertEquals(
        "123.45600000000000000000",
        Decimal128.create("123.456", SCALE).toPlainString()
    );

    assertEquals(
        "-123.45600000000000000000",
        Decimal128.create("-123.456", SCALE).toPlainString()
    );
  }

  @Test
  void shouldCreateZero() {
    assertEquals(
        "0.00000000000000000000",
        Decimal128.create("0", SCALE).toPlainString()
    );
  }

  @Test
  void shouldAddSameScale() {
    var result =
        Decimal128.create("1.25", SCALE)
            .add(Decimal128.create("2.5", SCALE));

    assertEquals(
        "3.75000000000000000000",
        result.toPlainString()
    );
  }

  @Test
  void shouldAddDifferentScales() {
    var result =
        Decimal128.create("1.25", 2)
            .add(Decimal128.create("2.5000", 4));

    assertEquals("3.7500", result.toPlainString());
  }

  @Test
  void shouldSubtract() {
    var result =
        Decimal128.create("10.5", SCALE)
            .subtract(Decimal128.create("3.25", SCALE));

    assertEquals(
        "7.25000000000000000000",
        result.toPlainString()
    );
  }

  @Test
  void shouldNegate() {
    assertEquals(
        "-12.50000000000000000000",
        Decimal128.create("12.5", SCALE)
            .negate()
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateAbsoluteValue() {
    assertEquals(
        "12.50000000000000000000",
        Decimal128.create("-12.5", SCALE)
            .abs()
            .toPlainString()
    );
  }

  @Test
  void shouldCompareValuesWithDifferentScales() {
    assertEquals(
        0,
        Decimal128.create("1.5", 1)
            .compareTo(Decimal128.create("1.50000", 5))
    );

    assertTrue(
        Decimal128.create("1.50001", 5)
            .compareTo(Decimal128.create("1.5", 1)) > 0
    );

    assertTrue(
        Decimal128.create("-1.6", 1)
            .compareTo(Decimal128.create("-1.5", 1)) < 0
    );
  }

  @Test
  void shouldReportSignAndZero() {
    assertTrue(Decimal128.create("0", SCALE).isZero());
    assertFalse(Decimal128.create("0.1", SCALE).isZero());

    assertTrue(Decimal128.create("-0.1", SCALE).isNegative());
    assertFalse(Decimal128.create("0", SCALE).isNegative());
    assertFalse(Decimal128.create("0.1", SCALE).isNegative());
  }

  @Test
  void fusedSumOfProductsRoundsOnlyOnce() {
    var tiny = Decimal128.create("0.00000000000000000001", SCALE);
    var half = Decimal128.create("0.5", SCALE);
    var zero = Decimal128.create("0", SCALE);

    var roundedSeparately = tiny.multiply(half).add(tiny.multiply(half));
    assertEquals(zero, roundedSeparately);

    var fused = Decimal128.productSum(tiny, half, tiny, half);
    assertEquals(tiny, fused);
  }

  @Test
  void fusedDifferenceOfProductsRetainsCancellationDigits() {
    var tiny = Decimal128.create("0.00000000000000000001", SCALE);
    var half = Decimal128.create("0.5", SCALE);
    var fused = Decimal128.productDifference(tiny, half, tiny.negate(), half);

    assertEquals(tiny, fused);
  }

  @Test
  void fusedProductsPreserveSignedArithmeticAndRejectScaleMismatch() {
    var a = Decimal128.create("3.75", SCALE);
    var b = Decimal128.create("-2", SCALE);
    var c = Decimal128.create("-1.25", SCALE);
    var d = Decimal128.create("4", SCALE);

    assertEquals(Decimal128.create("-12.5", SCALE),
        Decimal128.productSum(a, b, c, d));
    assertEquals(Decimal128.create("-2.5", SCALE),
        Decimal128.productDifference(a, b, c, d));

    assertThrows(IllegalArgumentException.class,
        () -> Decimal128.productSum(a, b, c, Decimal128.create("4", 2)));
  }

  @Test
  void shouldMultiplyPreservingScale() {
    var result =
        Decimal128.create("1.5", 2)
            .multiply(Decimal128.create("2.0", 2));

    assertEquals("3.00", result.toPlainString());
    assertEquals(2, result.scale());
  }

  @Test
  void shouldCalculateIntegerPower() {
    assertEquals(
        "8.00",
        Decimal128.create("2.00", 2)
            .pow(3)
            .toPlainString()
    );
  }

  /*
   * These tests describe the Decimal128 arithmetic we want after
   * wide Integer256 arithmetic has been integrated.
   */

  @Test
  void shouldDivideExactly() {
    assertEquals(
        "2.50000000000000000000",
        Decimal128.create("5")
            .divide(Decimal128.create("2"))
            .toPlainString()
    );
  }

  @Test
  void shouldDivideWithDifferentScales() {
    assertEquals(
        "2.50",
        Decimal128.create("5.00", 2)
            .divide(Decimal128.create("2.0", 1))
            .toPlainString()
    );
  }

  @Test
  void shouldDivideLogarithmValues() {
    Decimal128 numerator =
        Decimal128.create(
            "4.60517018598809136804",
            20
        );

    Decimal128 denominator =
        Decimal128.create(
            "2.30258509299404568402",
            20
        );

    assertEquals(
        "2.00000000000000000000",
        numerator.divide(denominator)
            .toPlainString()
    );
  }

  @Test
  void shouldDivideCalculatedLogarithms() {
    Decimal128 numerator =
        Decimal128.create("100", 20).ln();

    Decimal128 denominator =
        Decimal128.create("10", 20).ln();

    assertEquals(20, numerator.scale());
    assertEquals(20, denominator.scale());

    assertEquals(
        "2.00000000000000000000",
        numerator.divide(denominator)
            .toPlainString()
    );
  }

  @Test
  void shouldDivideNegativeValues() {
    assertEquals(
        "-2.50000000000000000000",
        Decimal128.create("-5")
            .divide(Decimal128.create("2"))
            .toPlainString()
    );

    assertEquals(
        "-2.50000000000000000000",
        Decimal128.create("5")
            .divide(Decimal128.create("-2"))
            .toPlainString()
    );

    assertEquals(
        "2.50000000000000000000",
        Decimal128.create("-5")
            .divide(Decimal128.create("-2"))
            .toPlainString()
    );
  }

  @Test
  void shouldDivideByZeroFail() {
    assertThrows(
        ArithmeticException.class,
        () -> Decimal128.create("1")
            .divide(Decimal128.ZERO)
    );
  }

  @Test
  void shouldRoundHalfEvenDown() {
    assertEquals(
        "1.2",
        Decimal128.create("2.5", 1)
            .divide(Decimal128.create("2", 0))
            .toPlainString()
    );
  }

  @Test
  void shouldRoundHalfEvenUp() {
    assertEquals(
        "1.4",
        Decimal128.create("2.7", 1)
            .divide(Decimal128.create("2", 0))
            .toPlainString()
    );
  }

  @Test
  void shouldRoundToNearest() {
    assertEquals(
        "1.2",
        Decimal128.create("3.7", 1)
            .divide(Decimal128.create("3", 0))
            .toPlainString()
    );

    assertEquals(
        "1.3",
        Decimal128.create("3.8", 1)
            .divide(Decimal128.create("3", 0))
            .toPlainString()
    );
  }

  @Test
  void shouldRoundParsedValueHalfEven() {
    assertEquals(
        "2.5",
        Decimal128.create("2.46", 1).toPlainString()
    );

    assertEquals(
        "2.4",
        Decimal128.create("2.45", 1).toPlainString()
    );

    assertEquals(
        "2.6",
        Decimal128.create("2.55", 1).toPlainString()
    );
  }

  @Test
  void shouldRoundMultiplicationHalfEven() {
    assertEquals(
        "2.2",
        Decimal128.create("1.5", 1)
            .multiply(Decimal128.create("1.5", 1))
            .toPlainString()
    );

    assertEquals(
        "2.6",
        Decimal128.create("1.5", 1)
            .multiply(Decimal128.create("1.7", 1))
            .toPlainString()
    );
  }

  @Test
  void shouldRaiseToIntegerPower() {
    assertEquals(
        "1.00",
        Decimal128.create("1.23", 2)
            .pow(0)
            .toPlainString()
    );

    assertEquals(
        "1.50",
        Decimal128.create("1.50", 2)
            .pow(1)
            .toPlainString()
    );

    assertEquals(
        "2.25",
        Decimal128.create("1.50", 2)
            .pow(2)
            .toPlainString()
    );

    assertEquals(
        "3.38",
        Decimal128.create("1.50", 2)
            .pow(3)
            .toPlainString()
    );
  }

  @Test
  void shouldRaiseToDecimalIntegerPower() {
    assertEquals(
        "8.00",
        Decimal128.create("2.00", 2)
            .pow(Decimal128.create("3.00", 2))
            .toPlainString()
    );
  }

  @Test
  void shouldRejectNegativeIntegerPower() {
    assertThrows(
        ArithmeticException.class,
        () -> Decimal128.create("2.00", 2).pow(-1)
    );
  }

  @Test
  void shouldCalculateSquareRoot() {
    var result =
        Decimal128.create("2", SCALE).sqrt();

    assertEquals(
        "1.41421356237309504880",
        result.toPlainString()
    );
  }

  @Test
  void shouldCalculateNaturalLogarithm() {
    var result =
        Decimal128.create("2", SCALE).ln();

    assertEquals(
        "0.69314718055994530942",
        result.toPlainString()
    );
  }

  @Test
  void shouldCalculateLogarithmOfTinyPositiveValuesWithoutReciprocalOverflow() {
    var small = Decimal128.create("0.00000000000000000001", SCALE);
    var naturalLogarithm = small.ln();
    var commonLogarithm = small.log10();

    assertTrue(Double.isFinite(naturalLogarithm.toDoubleValue()));
    assertTrue(Math.abs(naturalLogarithm.toDoubleValue() - Math.log(1.0e-20)) < 1.0e-12);
    assertTrue(Math.abs(commonLogarithm.toDoubleValue() + 20.0) < 1.0e-12);
  }

  @Test
  void shouldCalculateNaturalLogarithmWithGuardDigits() {
    Decimal128 result =
        Decimal128.create("2", 30).ln();

    assertEquals(
        "0.693147180559945309417232121458",
        result.toPlainString()
    );
  }

  @Test
  void shouldHaveCorrectLn10Constant() {
    assertEquals(
        "2.30258509299404568402",
        Decimal128Constants.ln10(20)
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateNaturalLogarithmOfTen() {
    assertEquals(
        "2.30258509299404568402",
        Decimal128.create("10", 20)
            .ln()
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateNaturalLogarithmOfOneHundred() {
    assertEquals(
        "4.60517018598809136804",
        Decimal128.create("100", 20)
            .ln()
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateBase10Logarithm() {
    var result =
        Decimal128.create("100", SCALE).log10();

    assertEquals(
        "2.00000000000000000000",
        result.toPlainString()
    );
  }

  @Test
  void shouldCalculateExponentialOfZero() {
    assertEquals(
        "1.00000000000000000000",
        Decimal128.create("0", 20)
            .exp()
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateExponentialOfOne() {
    assertEquals(
        "2.71828182845904523536",
        Decimal128.create("1", 20)
            .exp()
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateExponentialOfMinusOne() {
    assertEquals(
        "0.36787944117144232160",
        Decimal128.create("-1", 20)
            .exp()
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateExponentialOfTwo() {
    assertEquals(
        "7.38905609893065022723",
        Decimal128.create("2", 20)
            .exp()
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateExponentialOfTen() {
    assertEquals(
        "22026.46579480671651695790",
        Decimal128.create("10", 20)
            .exp()
            .toPlainString()
    );
  }

  @Test
  void shouldRaiseToFractionalPower() {
    assertEquals(
        "2.00",
        Decimal128.create("4.00", 2)
            .pow(Decimal128.create("0.50", 2))
            .toPlainString()
    );
  }

  @Test
  void shouldRaiseToNegativeFractionalPower() {
    assertEquals(
        "0.50",
        Decimal128.create("4.00", 2)
            .pow(Decimal128.create("-0.50", 2))
            .toPlainString()
    );
  }

  @Test
  void shouldRejectZeroToNegativePower() {
    assertThrows(
        ArithmeticException.class,
        () -> Decimal128.create("0.00", 2)
            .pow(Decimal128.create("-1.00", 2))
    );
  }

  @Test
  void shouldRejectNegativeBaseWithFractionalPower() {
    assertThrows(
        ArithmeticException.class,
        () -> Decimal128.create("-4.00", 2)
            .pow(Decimal128.create("0.50", 2))
    );
  }

  @Test
  void shouldCalculateAtanOfZero() {
    assertEquals(
        "0.00000000000000000000",
        Decimal128.create("0", 20)
            .atan()
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateAtanOfOne() {
    assertEquals(
        "0.78539816339744830962",
        Decimal128.create("1", 20)
            .atan()
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateAtanOfHalf() {
    assertEquals(
        "0.46364760900080611621",
        Decimal128.create("0.5", 20)
            .atan()
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateAtanOfNegativeHalf() {
    assertEquals(
        "-0.46364760900080611621",
        Decimal128.create("-0.5", 20)
            .atan()
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateAtanOfTwo() {
    assertEquals(
        "1.10714871779409050302",
        Decimal128.create("2", 20)
            .atan()
            .toPlainString()
    );
  }

  @Test
  void shouldCalculateHypot() {
    assertEquals(
        "5.00000000000000000000",
        Decimal128.create("3", 20)
            .hypot(Decimal128.create("4", 20))
            .toPlainString()
    );
  }

}
