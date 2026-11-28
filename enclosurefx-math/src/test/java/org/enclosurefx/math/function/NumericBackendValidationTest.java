package org.enclosurefx.math.function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.MathContext;
import java.math.RoundingMode;
import org.enclosurefx.math.Values;
import org.enclosurefx.math.fast.Decimal128;
import org.junit.jupiter.api.Test;

/**
 * Backend-independent numerical validation against independently specified
 * mathematical constants and identities. No loudspeaker model dependencies.
 */
final class NumericBackendValidationTest {

  @Test
  void standardFunctionsMatchIndependentReferences() {
    validate("Double", new DoubleEvaluator(), 1.0e-12);
    validate("Decimal128", new Decimal128Evaluator(Decimal128.DEFAULT_SCALE), 1.0e-11);
    validate("BigDecimal", new BigDecimalEvaluator(new MathContext(40, RoundingMode.HALF_EVEN)), 1.0e-12);
  }

  private static <T> void validate(String backend, ValueEvaluator<T> evaluator, double tolerance) {
    assertClose(backend, "sqrt(2)", Math.sqrt(2.0),
        evaluator.toDouble(evaluator.sqrt(evaluator.fromInt(2))), tolerance);

    assertClose(backend, "2^(-1/2)", 1.0 / Math.sqrt(2.0),
        evaluator.toDouble(evaluator.pow(evaluator.fromInt(2),
            evaluator.divide(evaluator.fromInt(-1), evaluator.fromInt(2)))), tolerance);

    assertClose(backend, "hypot(3,4)", 5.0,
        evaluator.toDouble(evaluator.hypot(evaluator.fromInt(3), evaluator.fromInt(4))), tolerance);

    assertClose(backend, "log10(1000)", 3.0,
        evaluator.toDouble(evaluator.log10(evaluator.fromInt(1000))), tolerance);

    assertClose(backend, "log10(10^-20)", -20.0,
        evaluator.toDouble(evaluator.log10(evaluator.apply(Values.decimal("0.00000000000000000001")))),
        tolerance);

    assertClose(backend, "atan2(1,-1)", 3.0 * Math.PI / 4.0,
        evaluator.toDouble(evaluator.atan2(evaluator.one(), evaluator.fromInt(-1))), tolerance);

    assertClose(backend, "atan2(-1,-1)", -3.0 * Math.PI / 4.0,
        evaluator.toDouble(evaluator.atan2(evaluator.fromInt(-1), evaluator.fromInt(-1))), tolerance);

    var piSixth = evaluator.divide(evaluator.pi(), evaluator.fromInt(6));
    assertClose(backend, "sin(pi/6)", 0.5,
        evaluator.toDouble(evaluator.sin(piSixth)), tolerance);

    var piThird = evaluator.divide(evaluator.pi(), evaluator.fromInt(3));
    assertClose(backend, "cos(pi/3)", 0.5,
        evaluator.toDouble(evaluator.cos(piThird)), tolerance);

    var angle = evaluator.divide(evaluator.pi(), evaluator.fromInt(7));
    var sumOfSquares = evaluator.add(
        evaluator.square(evaluator.sin(angle)),
        evaluator.square(evaluator.cos(angle)));
    assertClose(backend, "sin²(pi/7)+cos²(pi/7)", 1.0,
        evaluator.toDouble(sumOfSquares), tolerance);

    var shifted = evaluator.add(angle,
        evaluator.multiply(evaluator.fromInt(2), evaluator.pi()));
    assertClose(backend, "sin(x+2pi)=sin(x)",
        evaluator.toDouble(evaluator.sin(angle)),
        evaluator.toDouble(evaluator.sin(shifted)), tolerance);
    assertClose(backend, "cos(x+2pi)=cos(x)",
        evaluator.toDouble(evaluator.cos(angle)),
        evaluator.toDouble(evaluator.cos(shifted)), tolerance);
  }

  private static void assertClose(String backend, String operation, double expected,
      double actual, double tolerance) {
    assertTrue(Double.isFinite(actual), backend + ": " + operation + " is not finite");
    assertEquals(expected, actual, tolerance, backend + ": " + operation);
  }
}
