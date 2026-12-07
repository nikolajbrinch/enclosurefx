package org.enclosurefx.physics.vented.formulas;

import static org.enclosurefx.test.math.TestMath.assertValueCloseTo;

import org.enclosurefx.math.Rational;
import org.junit.jupiter.api.Test;

final class VentedLossFormulasTest {

  @Test
  void absorptionResistance() {
    /*
     * Rab = 1 / (omegaB * Cb * Qa)
     *
     * omegaB = 2
     * Cb     = 1/4
     * Qa     = 5
     *
     * Rab = 1 / (2 * 1/4 * 5)
     *     = 1 / (5/2)
     *     = 2/5
     */
    var omegaB = Rational.of(2);
    var boxCompliance = Rational.of(1, 4);
    var qa = Rational.of(5);

    var result =
        VentedLossFormulas.absorptionResistance(
            omegaB,
            boxCompliance,
            qa);

    assertValueCloseTo(
        Rational.of(2, 5),
        result,
        "1E-20");
  }

  @Test
  void leakageConductance() {
    /*
     * Gl = omegaB * Cb / Ql
     *
     * omegaB = 2
     * Cb     = 1/4
     * Ql     = 5
     *
     * Gl = 2 * 1/4 / 5
     *    = 1/10
     */
    var omegaB = Rational.of(2);
    var boxCompliance = Rational.of(1, 4);
    var ql = Rational.of(5);

    var result =
        VentedLossFormulas.leakageConductance(
            omegaB,
            boxCompliance,
            ql);

    assertValueCloseTo(
        Rational.of(1, 10),
        result,
        "1E-20");
  }

  @Test
  void portResistance() {
    /*
     * Rap = omegaB * Mv / Qp
     *
     * omegaB = 2
     * Mv     = 3
     * Qp     = 4
     *
     * Rap = 2 * 3 / 4
     *     = 3/2
     */
    var omegaB = Rational.of(2);
    var ventMass = Rational.of(3);
    var qp = Rational.of(4);

    var result =
        VentedLossFormulas.portResistance(
            omegaB,
            ventMass,
            qp);

    assertValueCloseTo(
        Rational.of(3, 2),
        result,
        "1E-20");
  }
}
