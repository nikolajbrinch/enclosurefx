package org.enclosurefx.physics.vented.calculations;

import org.enclosurefx.math.Rational;
import org.enclosurefx.physics.vented.formulas.VentedLossFormulas;
import org.enclosurefx.test.math.TestMath;
import org.junit.jupiter.api.Test;

class VentedLeakageNetworkTest {

  @Test
  void leakageConductanceProducesExpectedBoxImpedanceAtTuning() {
    /*
     * Ql-only enclosure.
     *
     * omegaB = 2
     * Cb     = 1/4
     * Ql     = 5
     *
     * Small leakage definition:
     *
     *   Gl = omegaB * Cb / Ql
     *      = 2 * 1/4 / 5
     *      = 1/10
     *
     * Vent mass:
     *
     *   Mv = 1 / (omegaB^2 * Cb)
     *      = 1 / (4 * 1/4)
     *      = 1
     *
     * At omega = omegaB:
     *
     *   Zc = -j / (omega * Cb)
     *      = -2j
     *
     *   Zv = j * omega * Mv
     *      = 2j
     *
     * Therefore:
     *
     *   1/Zc + 1/Zv = 0
     *
     * and:
     *
     *   Ybox = Gl = 1/10
     *
     * hence:
     *
     *   Zbox = 10
     */
    var omegaB = TestMath.evaluate(Rational.of(2));
    var boxCompliance = TestMath.evaluate(Rational.of(1, 4));
    var ql = TestMath.evaluate(Rational.of(5));
    var ventMass = TestMath.evaluate(Rational.ONE);
    var leakageConductance = TestMath.EVALUATOR.apply(
        VentedLossFormulas.leakageConductance(Rational.of(2), Rational.of(1, 4), Rational.of(5)));
    var zero = TestMath.evaluate(Rational.ZERO);
    var calculator = new VentedEnclosureNetworkCalculator<>(TestMath.EVALUATOR);
    var state = calculator.calculate(omegaB, boxCompliance, ventMass,
        zero, // Rab = 0 -> Qa = infinity
        leakageConductance,
        zero);                // Rap = 0 -> Qp = infinity

    TestMath.assertBigDecimalCloseTo("0.1", leakageConductance, "1E-20");
    TestMath.assertBigDecimalCloseTo("0", state.boxImpedance().imaginary(), "1E-20");
    TestMath.assertBigDecimalCloseTo("10", state.boxImpedance().real(), "1E-20");
  }

  @Test
  void leakageConductanceProducesExpectedBoxImpedanceAwayFromTuning() {
    /*
     * Same Ql-only enclosure as the tuning test,
     * but evaluated at omega = 1.
     *
     * Gl = 1/10
     * Cb = 1/4
     * Mv = 1
     *
     * Zc = -4j
     * Zv = +j
     *
     * Ybox = 1/10 - 3/4 j
     *
     * Zbox = 40/229 + j 300/229
     */
    var omega = TestMath.evaluate(Rational.ONE);
    var boxCompliance = TestMath.evaluate(Rational.of(1, 4));
    var ventMass = TestMath.evaluate(Rational.ONE);
    var leakageConductance = TestMath.EVALUATOR.apply(
        VentedLossFormulas.leakageConductance(Rational.of(2), Rational.of(1, 4), Rational.of(5)));
    var zero = TestMath.evaluate(Rational.ZERO);
    var calculator = new VentedEnclosureNetworkCalculator<>(TestMath.EVALUATOR);
    var state = calculator.calculate(omega, boxCompliance, ventMass, zero, leakageConductance, zero);

    TestMath.assertBigDecimalCloseTo(TestMath.evaluate(Rational.of(40, 229)), state.boxImpedance().real(), "1E-20");
    TestMath.assertBigDecimalCloseTo(TestMath.evaluate(Rational.of(300, 229)), state.boxImpedance().imaginary(), "1E-20");
  }
}
