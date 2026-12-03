package org.enclosurefx.physics.calculations;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.physics.formulas.AcousticConstants;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

/** Regression for a driver with Vas, Sd and Fs but neither Cms nor Mms. */
class ThieleSmallResolutionConsistencyTest {

  @Test
  void derivesCmsAndThenMmsFromVasSdAndFs() {
    var supplied = TestDrivers.eighteenSound10NW650Supplied().parameters();
    var incomplete = supplied.withCms(missing()).withMms(missing());
    var resolved = new ThieleSmallResolver().apply(incomplete);

    var cms = EVALUATOR.apply(resolved.cms().optional().orElseThrow().metresPerNewton());
    var mms = EVALUATOR.apply(resolved.mms().optional().orElseThrow().kilograms());
    var sd = EVALUATOR.apply(supplied.sd().optional().orElseThrow().squareMetres());
    var vas = EVALUATOR.apply(supplied.vas().optional().orElseThrow().cubicMetres());
    var rho = EVALUATOR.apply(AcousticConstants.AIR_DENSITY.kilogramsPerCubicMetre());
    var c = EVALUATOR.apply(AcousticConstants.SPEED_OF_SOUND.metresPerSecond());
    var omega = EVALUATOR.multiply(EVALUATOR.apply(FormulaConstants.TWO_PI),
        EVALUATOR.apply(supplied.fs().optional().orElseThrow().hertz()));

    var impliedVas = EVALUATOR.multiply(cms,
        EVALUATOR.multiply(rho, EVALUATOR.multiply(EVALUATOR.square(c), EVALUATOR.square(sd))));
    var impliedOmegaSquared = EVALUATOR.divide(EVALUATOR.one(), EVALUATOR.multiply(mms, cms));

    assertTrue(Math.abs(EVALUATOR.toDouble(impliedVas) - EVALUATOR.toDouble(vas)) < 1.0e-12);
    assertTrue(Math.abs(EVALUATOR.toDouble(impliedOmegaSquared) -
        EVALUATOR.toDouble(EVALUATOR.square(omega))) < 1.0e-8);
  }
}
