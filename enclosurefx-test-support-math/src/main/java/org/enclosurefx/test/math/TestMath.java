package org.enclosurefx.test.math;


import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.function.ValueEvaluator;

public final class TestMath {

  public static final ValueEvaluator<BigDecimal> EVALUATOR = new BigDecimalEvaluator(DecimalMath.MC);

  private TestMath() {
  }

  public static BigDecimal evaluate(Value value) {
    return EVALUATOR.apply(value);
  }

  public static void assertBigDecimalCloseTo(BigDecimal expected, BigDecimal actual, String tolerance) {
    var difference = actual.subtract(expected).abs();

    assertTrue(difference.compareTo(new BigDecimal(tolerance)) <= 0,
        () -> "Expected " + expected + " ± " + tolerance + ", but was " + actual);
  }

  public static void assertBigDecimalCloseTo(String expected, BigDecimal actual, String tolerance) {
    assertBigDecimalCloseTo(new BigDecimal(expected), actual, tolerance);
  }

  public static void assertValueCloseTo(Value expected, Value actual, String tolerance) {
    assertBigDecimalCloseTo(evaluate(expected), evaluate(actual), tolerance);
  }
}
