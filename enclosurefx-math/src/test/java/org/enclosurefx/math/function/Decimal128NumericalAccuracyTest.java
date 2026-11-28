package org.enclosurefx.math.function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.enclosurefx.math.fast.Decimal128;
import org.junit.jupiter.api.Test;

/**
 * Checks Decimal128 fixed-point results against independent decimal constants
 * without reducing the comparison to binary double precision.
 * BigDecimal is used by tests only, never as a Decimal128 calculation fallback.
 */
final class Decimal128NumericalAccuracyTest {
  private static final int SCALE = Decimal128.DEFAULT_SCALE;
  private static final BigDecimal TOLERANCE = new BigDecimal("0.00000000000000000005");
  private final Decimal128Evaluator evaluator = new Decimal128Evaluator(SCALE);

  @Test
  void transcendentalFunctionsMatchDecimalReferenceValues() {
    assertClose("sqrt(2)", evaluator.sqrt(evaluator.fromInt(2)),
        "1.41421356237309504880");
    assertClose("log10(2)", evaluator.log10(evaluator.fromInt(2)),
        "0.30102999566398119521");
    assertClose("log10(1e-20)",
        evaluator.log10(Decimal128.create("0.00000000000000000001", SCALE)),
        "-20");
    assertClose("sin(pi/6)",
        evaluator.sin(evaluator.divide(evaluator.pi(), evaluator.fromInt(6))),
        "0.5");
    assertClose("cos(pi/3)",
        evaluator.cos(evaluator.divide(evaluator.pi(), evaluator.fromInt(3))),
        "0.5");
    assertClose("atan2(1,1)", evaluator.atan2(evaluator.one(), evaluator.one()),
        "0.78539816339744830962");
  }

  @Test
  void hornerTrigonometryPreservesTwentyDecimalPlacesAcrossQuadrants() {
    String[][] samples = {
        {"0", "0", "1"},
        {"0.125", "0.12467473338522768996", "0.99219766722932905315"},
        {"0.5", "0.47942553860420300027", "0.87758256189037271612"},
        {"1", "0.84147098480789650665", "0.54030230586813971740"},
        {"1.5", "0.99749498660405443094", "0.07073720166770291009"},
        {"2", "0.90929742682568169540", "-0.41614683654714238699"},
        {"3", "0.14112000805986722210", "-0.98999249660044545727"},
        {"4", "-0.75680249530792825137", "-0.65364362086361191464"},
        {"5", "-0.95892427466313846889", "0.28366218546322626447"},
        {"6", "-0.27941549819892587281", "0.96017028665036602055"}
    };

    for (String[] sample : samples) {
      var angle = Decimal128.create(sample[0], SCALE);
      assertClose("sin(" + sample[0] + ")", evaluator.sin(angle), sample[1]);
      assertClose("cos(" + sample[0] + ")", evaluator.cos(angle), sample[2]);
    }
  }

  @Test
  void hornerAgreesWithHighPrecisionReferenceNearQuadrantBoundaries() {
    var reference = new BigDecimalEvaluator(new java.math.MathContext(45));
    String[] radians = {
        "-6.28318530717958647692",
        "-4.71238898038468985769",
        "-3.14159265358979323846",
        "-1.57079632679489661923",
        "-0.78539816339744830962",
        "-0.000000001",
        "0",
        "0.000000001",
        "0.78539816339744830962",
        "1.57079632679489661923",
        "3.14159265358979323846",
        "4.71238898038468985769",
        "6.28318530717958647692"
    };

    // Inputs are exact 20-scale decimal radians, not the exact symbolic
    // multiples of pi. The reference sees the very same decimal input.
    for (var radian : radians) {
      var argument = Decimal128.create(radian, SCALE);
      var highPrecisionAngle = new BigDecimal(radian);
      assertClose("sin(" + radian + ")", evaluator.sin(argument),
          reference.sin(highPrecisionAngle).toPlainString());
      assertClose("cos(" + radian + ")", evaluator.cos(argument),
          reference.cos(highPrecisionAngle).toPlainString());
    }
  }

  @Test
  void fusedMultiplyAddKeepsHalfUlpContributions() {
    var halfUlp = Decimal128.create("0.5", SCALE);
    var ulp = Decimal128.create("0.00000000000000000001", SCALE);
    // Exact intermediate: 1e-20 * 0.5 + 1e-20 = 1.5e-20.
    // HALF_EVEN rounds that halfway result to 2e-20. Rounding the
    // multiplication first instead produces 0 + 1e-20.
    var separatelyRounded = ulp.multiply(halfUlp).add(ulp);
    assertEquals("0.00000000000000000001", separatelyRounded.toPlainString(),
        "separately rounded multiply/add");

    var fused = Decimal128.fma(ulp, halfUlp, ulp);
    assertEquals("0.00000000000000000002", fused.toPlainString(),
        "fused 1.5 ULP should round to even 2 ULP");
  }

  private static void assertClose(String operation, Decimal128 actual, String expected) {
    BigDecimal difference = new BigDecimal(actual.toPlainString())
        .subtract(new BigDecimal(expected)).abs();
    assertTrue(difference.compareTo(TOLERANCE) <= 0,
        () -> operation + ": expected " + expected + " +/- " + TOLERANCE
            + " but got " + actual.toPlainString() + " (error " + difference + ")");
  }
}
