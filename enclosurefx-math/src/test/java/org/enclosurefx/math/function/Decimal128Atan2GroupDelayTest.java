package org.enclosurefx.math.function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.MathContext;
import org.enclosurefx.math.fast.Decimal128;
import org.junit.jupiter.api.Test;

/**
 * Regression for signed atan-series convergence during pi/4 reduction.
 * Group delay magnifies phase errors at neighboring frequencies.
 */
class Decimal128Atan2GroupDelayTest {
  private static final int SCALE = Decimal128.DEFAULT_SCALE;
  private static final Decimal128Evaluator FIXED = new Decimal128Evaluator(SCALE);
  private static final BigDecimalEvaluator REFERENCE =
      new BigDecimalEvaluator(new MathContext(40));

  @Test
  void atan2AgreesWithDoubleAndBigDecimalAcrossSignedPiOverFourReduction() {
    // |y/x| in (tan(pi/8), 1) produces a NEGATIVE transformed
    // argument (ratio-1)/(ratio+1) in the positive-quadrant branch.
    String[][] inputs = {
        {"0.5", "1"}, {"0.6", "1"}, {"0.75", "1"},
        {"0.95", "1"}, {"0.999", "1"},
        {"-0.5", "1"}, {"-0.6", "1"}, {"-0.75", "1"},
        {"0.6", "-1"}, {"-0.6", "-1"},
        {"1", "0.6"}, {"-1", "0.6"},
        {"1", "-0.6"}, {"-1", "-0.6"}
    };
    for (String[] input : inputs) {
      var y = new BigDecimal(input[0]);
      var x = new BigDecimal(input[1]);
      var fixed = FIXED.atan2(Decimal128.create(input[0], SCALE),
          Decimal128.create(input[1], SCALE));
      double expectedDouble = Math.atan2(y.doubleValue(), x.doubleValue());
      double expectedBigDecimal = REFERENCE.atan2(y, x).doubleValue();

      assertEquals(expectedBigDecimal, fixed.toDoubleValue(), 1.0e-14,
          "Decimal128 vs BigDecimal atan2(" + y + ", " + x + ")");
      assertEquals(expectedDouble, fixed.toDoubleValue(), 1.0e-14,
          "Decimal128 vs Double atan2(" + y + ", " + x + ")");
    }
  }

  @Test
  void groupDelayFromAdjacentAtan2SamplesRemainsSmooth() {
    // H(j*w) = 1 / (1+j*w*tau); phase = -atan(w*tau).
    // Use an equivalent complex-phase pair (x=1, y=-w*tau).
    // Samples deliberately traverse the interval 0.5...0.9,
    // which previously exposed premature signed-series termination.
    double tauSeconds = 0.01;
    double previousDelay = Double.NaN;
    for (int hz = 9; hz <= 13; hz++) {
      double fLeft = hz - 0.5;
      double fRight = hz + 0.5;
      var yLeft = Decimal128.create(Double.toString(-2 * Math.PI * fLeft * tauSeconds), SCALE);
      var yRight = Decimal128.create(Double.toString(-2 * Math.PI * fRight * tauSeconds), SCALE);
      var x = Decimal128.create("1", SCALE);

      var phiLeft = FIXED.atan2(yLeft, x);
      var phiRight = FIXED.atan2(yRight, x);
      double delay = -(phiRight.subtract(phiLeft).toDoubleValue())
          / (2 * Math.PI * (fRight - fLeft));

      double centerOmegaTau = 2 * Math.PI * hz * tauSeconds;
      double analytic = tauSeconds / (1 + centerOmegaTau * centerOmegaTau);
      assertEquals(analytic, delay, 2.0e-6, "group delay near " + hz + " Hz");
      if (!Double.isNaN(previousDelay)) {
        assertTrue(delay < previousDelay,
            "group delay should decrease smoothly as frequency increases");
      }
      previousDelay = delay;
    }
  }
}
