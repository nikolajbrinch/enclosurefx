package org.enclosurefx.math.function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.MathContext;

import org.enclosurefx.math.Pi;
import org.enclosurefx.math.Rational;
import org.junit.jupiter.api.Test;

class DecimalEvaluatorTest {

  private final BigDecimalEvaluator evaluator = new BigDecimalEvaluator(new MathContext(20));

  private static void assertClose(String expected, BigDecimal actual, String tolerance) {
    var difference = actual.subtract(new BigDecimal(expected)).abs();

    assertTrue(difference.compareTo(new BigDecimal(tolerance)) <= 0,
        () -> "Expected " + expected + " ± " + tolerance + ", but was " + actual);
  }

  @Test
  void evaluatesIntegerRational() {
    var result = evaluator.apply(Rational.of(42));

    assertEquals(new BigDecimal("42"), result);
  }

  @Test
  void evaluatesFraction() {
    var result = evaluator.apply(Rational.of(1, 4));

    assertEquals(new BigDecimal("0.25"), result);
  }

  @Test
  void evaluatesRepeatingFractionUsingMathContext() {
    var result = evaluator.apply(Rational.of(1, 3));

    assertEquals("0.33333333333333333333", result.toPlainString());
  }

  @Test
  void evaluatesAddition() {
    var expression = Rational.of(1, 2).add(Rational.of(1, 4));

    var result = evaluator.apply(expression);

    assertEquals(new BigDecimal("0.75"), result);
  }

  @Test
  void evaluatesSubtraction() {
    var expression = Rational.of(3, 4).subtract(Rational.of(1, 4));

    var result = evaluator.apply(expression);

    assertEquals(0, new BigDecimal("0.5").compareTo(result));
  }

  @Test
  void evaluatesMultiplication() {
    var expression = Rational.of(2, 3).multiply(Rational.of(3, 4));

    var result = evaluator.apply(expression);

    assertEquals(0, new BigDecimal("0.5").compareTo(result));
  }

  @Test
  void evaluatesDivision() {
    var expression = Rational.of(1, 2).divide(Rational.of(1, 4));

    var result = evaluator.apply(expression);

    assertEquals(0, new BigDecimal("2").compareTo(result));
  }

  @Test
  void evaluatesIntegerPower() {
    var expression = Rational.of(3).pow(4);

    var result = evaluator.apply(expression);

    assertEquals(0, new BigDecimal("81").compareTo(result));
  }

  @Test
  void evaluatesSquareRoot() {
    var expression = Rational.of(4).sqrt();

    var result = evaluator.apply(expression);

    assertEquals(0, new BigDecimal("2").compareTo(result));
  }

  @Test
  void evaluatesAbsoluteValue() {
    var expression = Rational.of(-7, 2).abs();

    var result = evaluator.apply(expression);

    assertEquals(0, new BigDecimal("3.5").compareTo(result));
  }

  @Test
  void evaluatesPi() {
    var result = evaluator.apply(Pi.INSTANCE);

    assertEquals("3.1415926535897932385", result.toPlainString());
  }

  @Test
  void evaluatesCompoundExpression() {
    var expression = Rational.of(2).multiply(Pi.INSTANCE).multiply(10).pow(2);

    var result = evaluator.apply(expression);

    assertClose("3947.8417604357434476", result, "0.0000000000000000001");
  }
}
