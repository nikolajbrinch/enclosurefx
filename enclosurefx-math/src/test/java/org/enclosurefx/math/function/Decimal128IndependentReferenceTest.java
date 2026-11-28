package org.enclosurefx.math.function;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Random;
import org.enclosurefx.math.fast.Decimal128;
import org.junit.jupiter.api.Test;

/**
 * Reproducible cross-check against java.math, not another Decimal128 method.
 * Uses a fixed seed and independent arithmetic for the expected results.
 * Does not replace the exact boundary tests in Decimal128Test.
 */
final class Decimal128IndependentReferenceTest {
  private static final int SCALE = Decimal128.DEFAULT_SCALE;
  private static final MathContext MC = new MathContext(40, RoundingMode.HALF_EVEN);
  private static final BigDecimal MAX_ERROR = new BigDecimal("0.00000000000000000010");
  private static final Decimal128Evaluator DECIMAL = new Decimal128Evaluator(SCALE);
  private static final BigDecimalEvaluator BIG = new BigDecimalEvaluator(MC);

  @Test
  void deterministicSignedArithmeticMatchesIndependentFortyDigitReference() {
    var random = new Random(0x51A7E128L);
    for (int i = 0; i < 256; i++) {
      // The 1e-4 grid is exact in Decimal128 at scale 20. Keep
      // denominators away from zero to test accuracy, not domain errors.
      var a = BigDecimal.valueOf(random.nextInt(200001) - 100000, 4);
      var b = BigDecimal.valueOf(random.nextInt(200001) - 100000, 4);
      if (b.abs().compareTo(new BigDecimal("0.1")) < 0) {
        b = b.add(new BigDecimal("0.5"));
      }

      var fixedA = Decimal128.create(a.toPlainString(), SCALE);
      var fixedB = Decimal128.create(b.toPlainString(), SCALE);
      assertClose("add sample " + i, a.add(b), fixedA.add(fixedB));
      assertClose("subtract sample " + i, a.subtract(b), fixedA.subtract(fixedB));
      assertClose("multiply sample " + i, a.multiply(b), fixedA.multiply(fixedB));
      assertClose("divide sample " + i, a.divide(b, MC), fixedA.divide(fixedB));

      // Signed fused products and cancellation, with a single final rounding.
      var c = BigDecimal.valueOf(random.nextInt(200001) - 100000, 4);
      var d = BigDecimal.valueOf(random.nextInt(200001) - 100000, 4);
      var fixedC = Decimal128.create(c.toPlainString(), SCALE);
      var fixedD = Decimal128.create(d.toPlainString(), SCALE);
      assertClose("fused product difference sample " + i,
          a.multiply(b).subtract(c.multiply(d)),
          Decimal128.productDifference(fixedA, fixedB, fixedC, fixedD));
      assertClose("fused product sum sample " + i,
          a.multiply(b).add(c.multiply(d)),
          Decimal128.productSum(fixedA, fixedB, fixedC, fixedD));
    }
  }

  @Test
  void signedAtan2MatchesIndependentBigDecimalAndDoubleInAllQuadrants() {
    var random = new Random(0xA7A22026L);
    for (int i = 0; i < 128; i++) {
      // Includes both signs and many ratios around pi/4 reduction.
      BigDecimal y = BigDecimal.valueOf(random.nextInt(40001) - 20000, 4);
      BigDecimal x = BigDecimal.valueOf(random.nextInt(40001) - 20000, 4);
      if (x.signum() == 0 && y.signum() == 0) {
        x = BigDecimal.ONE;
      }
      final BigDecimal finalY = y;
      final BigDecimal finalX = x;
      var angle = DECIMAL.atan2(
          Decimal128.create(finalY.toPlainString(), SCALE),
          Decimal128.create(finalX.toPlainString(), SCALE));
      double expected = BIG.atan2(y, x).doubleValue();
      double actual = angle.toDoubleValue();
      assertTrue(Double.isFinite(actual));
      assertTrue(Math.abs(actual - expected) <= 1.0e-13,
          () -> "atan2(" + finalY + ", " + finalX + "): expected "
              + expected + " but was " + actual);
      assertTrue(Math.abs(actual - Math.atan2(y.doubleValue(), x.doubleValue())) <= 1.0e-13,
          () -> "atan2 disagrees with Math.atan2 at (" + finalY + ", " + finalX + ")");
    }
  }

  private static void assertClose(String label, BigDecimal expected, Decimal128 actual) {
    var difference = expected.subtract(new BigDecimal(actual.toPlainString())).abs();
    assertTrue(difference.compareTo(MAX_ERROR) <= 0,
        () -> label + " expected " + expected + " got "
            + actual.toPlainString() + " (error " + difference + ")");
  }
}
