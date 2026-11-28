package org.enclosurefx.math.function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import org.enclosurefx.math.Values;
import org.junit.jupiter.api.Test;

public class BigDecimalEvaluatorTest {

  private static final BigDecimal TOLERANCE = new BigDecimal("1E-18");

  @Test
  void shouldEvaluateFractionalPower() {
    var evaluator = new BigDecimalEvaluator(new MathContext(20, RoundingMode.HALF_EVEN));
    var expression = Values.decimal("4").pow(Values.decimal("0.5"));

    assertEquals(new BigDecimal("2.0000000000000000000"), evaluator.apply(expression));
  }

  @Test
  void shouldEvaluateLogWithSpecifiedBase() {
    var evaluator = new BigDecimalEvaluator(new MathContext(20, RoundingMode.HALF_EVEN));
    var expression = Values.decimal("8").log(Values.decimal("2"));
    var result = evaluator.apply(expression);

    assertEquals(0, new BigDecimal("3").compareTo(result));
  }

  @Test
  void shouldCalculateAtan2InFirstQuadrant() {
    var evaluator = new BigDecimalEvaluator(new MathContext(20, RoundingMode.HALF_EVEN));

    assertEquals(0, new BigDecimal("0.78539816339744830962").compareTo(evaluator.atan2(new BigDecimal("1"), new BigDecimal("1"))));
  }

  @Test
  void shouldCalculateAtan2InSecondQuadrant() {
    var evaluator = new BigDecimalEvaluator(new MathContext(20, RoundingMode.HALF_EVEN));

    assertEquals(0, new BigDecimal("2.3561944901923449288").compareTo(evaluator.atan2(new BigDecimal("1"), new BigDecimal("-1"))));
  }

  @Test
  void scaledZeroTerminatesTaylorSeries() {
    var evaluator = new BigDecimalEvaluator(new MathContext(34, RoundingMode.HALF_EVEN));
    var zero = new BigDecimal("0.00000000000000000000");
    assertEquals(0, evaluator.sin(zero).compareTo(BigDecimal.ZERO));
    assertEquals(0, evaluator.cos(zero).compareTo(BigDecimal.ONE));
  }

  @Test
  void sinZeroShouldBeZero() {
    var evaluator = new BigDecimalEvaluator(new MathContext(20, RoundingMode.HALF_EVEN));

    assertCloseTo("0.0", evaluator.sin(evaluator.fromInt(0)));
  }

  @Test
  void cosZeroShouldBeOne() {
    var evaluator = new BigDecimalEvaluator(new MathContext(20, RoundingMode.HALF_EVEN));

    assertCloseTo("1.0", evaluator.cos(evaluator.fromInt(0)));
  }

  @Test
  void sinPiOverSixShouldBeHalf() {
    var evaluator = new BigDecimalEvaluator(new MathContext(20, RoundingMode.HALF_EVEN));

    var angle = evaluator.divide(evaluator.pi(), evaluator.fromInt(6));

    assertCloseTo("0.5", evaluator.sin(angle));
  }

  @Test
  void cosPiOverThreeShouldBeHalf() {
    var evaluator = new BigDecimalEvaluator(new MathContext(20, RoundingMode.HALF_EVEN));

    var angle = evaluator.divide(evaluator.pi(), evaluator.fromInt(3));

    assertCloseTo("0.5", evaluator.cos(angle));
  }

  @Test
  void sinPiOverTwoShouldBeOne() {
    var evaluator = new BigDecimalEvaluator(new MathContext(20, RoundingMode.HALF_EVEN));

    var angle = evaluator.divide(evaluator.pi(), evaluator.fromInt(2));

    assertCloseTo("1.0", evaluator.sin(angle));

  }

  @Test
  void sinAndCosShouldSatisfyPythagoreanIdentity() {
    var evaluator = new BigDecimalEvaluator(new MathContext(20, RoundingMode.HALF_EVEN));

    var angle = evaluator.divide(evaluator.pi(), evaluator.fromInt(7));
    var sin = evaluator.sin(angle);
    var cos = evaluator.cos(angle);
    var sum = evaluator.add(evaluator.square(sin), evaluator.square(cos));

    assertCloseTo("1.0", sum);

  }

  @Test
  void cosineShouldBeNegativeInSecondQuadrant() {
    var evaluator = new BigDecimalEvaluator(new MathContext(20, RoundingMode.HALF_EVEN));

    var angle = evaluator.multiply(evaluator.pi(), evaluator.divide(evaluator.fromInt(2), evaluator.fromInt(3)));

    assertCloseTo("-0.5", evaluator.cos(angle));

  }


  private static void assertCloseTo(String expected, BigDecimal actual) {

    var expectedValue = new BigDecimal(expected);

    var difference = expectedValue.subtract(actual).abs();

    assertTrue(difference.compareTo(TOLERANCE) <= 0,
        () -> "Expected " + expectedValue + " ± " + TOLERANCE + ", but was " + actual + " (difference: " + difference + ")");
  }
}
