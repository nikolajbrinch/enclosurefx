package org.enclosurefx.math.function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.math.Values;
import org.enclosurefx.math.fast.Decimal128;
import org.junit.jupiter.api.Test;

public class Decimal128EvaluatorTest {

  @Test
  void sineAndCosineCompleteTheEvaluatorContract() {
    var evaluator = new Decimal128Evaluator(20);
    var zero = Decimal128.create("0", 20);
    assertEquals("0.00000000000000000000", evaluator.sin(zero).toPlainString());
    assertEquals("1.00000000000000000000", evaluator.cos(zero).toPlainString());
    var angle = Decimal128.create("0.52359877559829887308", 20);
    assertTrue(Math.abs(evaluator.sin(angle).toDoubleValue() - 0.5) < 1.0e-15);
    assertTrue(Math.abs(evaluator.cos(angle).toDoubleValue() - Math.sqrt(3) / 2) < 1.0e-15);
  }

  @Test
  void nativeTrigonometryHandlesAllQuadrantsAndPeriodicArguments() {
    var evaluator = new Decimal128Evaluator(20);
    var pi = evaluator.pi();
    var two = evaluator.two();
    var four = evaluator.fromInt(4);
    var quarterPi = evaluator.divide(pi, four);
    var threeQuarterPi = evaluator.multiply(quarterPi, evaluator.fromInt(3));

    assertTrue(Math.abs(evaluator.sin(quarterPi).toDoubleValue() - Math.sqrt(0.5)) < 1.0e-15);
    assertTrue(Math.abs(evaluator.cos(threeQuarterPi).toDoubleValue() + Math.sqrt(0.5)) < 1.0e-15);
    assertTrue(Math.abs(evaluator.sin(threeQuarterPi.negate()).toDoubleValue() + Math.sqrt(0.5)) < 1.0e-15);

    var angle = Decimal128.create("0.3", 20);
    var shifted = angle.add(pi.multiply(two).multiply(evaluator.fromInt(1000)));
    assertTrue(Math.abs(evaluator.sin(angle).toDoubleValue() - evaluator.sin(shifted).toDoubleValue()) < 1.0e-15);
    assertTrue(Math.abs(evaluator.cos(angle).toDoubleValue() - evaluator.cos(shifted).toDoubleValue()) < 1.0e-15);
  }

  @Test
  void shouldEvaluateArithmeticExpression() {
    var evaluator = new Decimal128Evaluator(20);

    var expression =
        Values.decimal("2.5")
            .multiply(Values.decimal("4"));

    assertEquals(
        "10.00000000000000000000",
        evaluator.apply(expression).toPlainString()
    );
  }

  @Test
  void shouldEvaluateFractionalPower() {
    var evaluator = new Decimal128Evaluator(20);

    var expression =
        Values.decimal("4")
            .pow(Values.decimal("0.5"));

    assertEquals(
        "2.00000000000000000000",
        evaluator.apply(expression).toPlainString()
    );
  }

  @Test
  void shouldCalculateAtan2InFirstQuadrant() {
    var evaluator = new Decimal128Evaluator(20);

    assertEquals(
        "0.78539816339744830962",
        evaluator.atan2(
            Decimal128.create("1", 20),
            Decimal128.create("1", 20)
        ).toPlainString()
    );
  }

  @Test
  void shouldCalculateAtan2InSecondQuadrant() {
    var evaluator = new Decimal128Evaluator(20);

    assertEquals(
        "2.35619449019234492885",
        evaluator.atan2(
            Decimal128.create("1", 20),
            Decimal128.create("-1", 20)
        ).toPlainString()
    );
  }

  @Test
  void shouldCalculateAtan2InThirdQuadrant() {
    var evaluator = new Decimal128Evaluator(20);

    assertEquals("-2.35619449019234492885", evaluator.atan2(Decimal128.create("-1", 20), Decimal128.create("-1", 20)).toPlainString());
  }

  @Test
  void shouldCalculateAtan2InFourthQuadrant() {
    var evaluator = new Decimal128Evaluator(20);

    assertEquals("-0.78539816339744830962", evaluator.atan2(Decimal128.create("-1", 20), Decimal128.create("1", 20)).toPlainString());
  }

  @Test
  void shouldCalculateAtan2OnPositiveYAxis() {
    var evaluator = new Decimal128Evaluator(20);

    assertEquals(
        "1.57079632679489661923",
        evaluator.atan2(
            Decimal128.create("1", 20),
            Decimal128.create("0", 20)
        ).toPlainString()
    );
  }

  @Test
  void shouldCalculateAtan2OnNegativeYAxis() {
    var evaluator = new Decimal128Evaluator(20);

    assertEquals(
        "-1.57079632679489661923",
        evaluator.atan2(
            Decimal128.create("-1", 20),
            Decimal128.create("0", 20)
        ).toPlainString()
    );
  }

  @Test
  void shouldCalculateAtan2OnNegativeXAxis() {
    var evaluator = new Decimal128Evaluator(20);

    assertEquals(
        "3.14159265358979323846",
        evaluator.atan2(
            Decimal128.create("0", 20),
            Decimal128.create("-1", 20)
        ).toPlainString()
    );
  }

  @Test
  void shouldCalculateAtan2OfZeroZero() {
    var evaluator = new Decimal128Evaluator(20);

    assertEquals(
        "0.00000000000000000000",
        evaluator.atan2(
            Decimal128.create("0", 20),
            Decimal128.create("0", 20)
        ).toPlainString()
    );
  }
}
