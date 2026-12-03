package org.enclosurefx.physics.vented.formulas;

import org.enclosurefx.domain.parameter.Parameters;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Rational;
import org.enclosurefx.test.math.TestMath;
import org.junit.jupiter.api.Test;

class VentedEnclosureFormulasTest {

  @Test
  void alpha() {
    /*
     * alpha = Vas / Vb
     *
     * Vas = 40 l
     * Vb  = 20 l
     *
     * alpha = 2
     */
    var vas = new Volume(Rational.of(40, 1000));
    var enclosureVolume = new Volume(Rational.of(20, 1000));
    var result = VentedEnclosureFormulas.alpha(vas, enclosureVolume);

    TestMath.assertValueCloseTo(Rational.of(2), result.value(), "1E-20");
  }

  @Test
  void h() {
    /*
     * h = Fb / Fs
     *
     * Fb = 40 Hz
     * Fs = 50 Hz
     *
     * h = 4/5
     */
    var tuning = new Frequency(Rational.of(40));
    var fs = new Frequency(Rational.of(50));
    var result = VentedEnclosureFormulas.h(tuning, fs);

    TestMath.assertValueCloseTo(Rational.of(4, 5), result.value(), "1E-20");
  }

  @Test
  void coefficientsWithInfiniteQaAndQlReduceToPublishedForm() {
    /*
     * For Qa -> infinity and Ql -> infinity:
     *
     * b3 = h / Qp
     * b4 = 1
     *
     * a0 = h^2
     *
     * a1 = h * alpha / Qp
     *      + h^2 / Qts
     *      + h / Qp
     *
     *    = h * (alpha + 1) / Qp
     *      + h^2 / Qts
     *
     * a2 = alpha
     *      + 1
     *      + h^2
     *      + h / (Qts * Qp)
     *
     * a3 = 1 / Qts
     *      + h / Qp
     *
     * a4 = 1
     */
    var h = new QFactor(Rational.of(4, 5));
    var alpha = new QFactor(Rational.of(2));
    var qts = new QFactor(Rational.of(1, 4));
    var qa = Parameters.<QFactor>missing();
    var ql = Parameters.<QFactor>missing();
    var qp = Parameters.supplied(new QFactor(Rational.of(5)));
    var b3 = VentedEnclosureFormulas.b3(h, qp);
    var b4 = VentedEnclosureFormulas.b4();
    var a0 = VentedEnclosureFormulas.a0(h, ql, qp);
    var a1 = VentedEnclosureFormulas.a1(h, alpha, qts, qa, ql, qp);
    var a2 = VentedEnclosureFormulas.a2(h, alpha, qts, qa, ql, qp);
    var a3 = VentedEnclosureFormulas.a3(h, alpha, qts, qa, ql, qp);
    var a4 = VentedEnclosureFormulas.a4(qa, ql);

    /*
     * h     = 4/5
     * alpha = 2
     * Qts   = 1/4
     * Qp    = 5
     *
     * b3 = (4/5) / 5
     *    = 4/25
     *
     * a0 = (4/5)^2
     *    = 16/25
     *
     * a1 = (4/5 * 3) / 5
     *      + (16/25) / (1/4)
     *
     *    = 12/25
     *      + 64/25
     *
     *    = 76/25
     *
     * a2 = 2 + 1 + 16/25
     *      + (4/5) / ((1/4) * 5)
     *
     *    = 3 + 16/25 + 16/25
     *    = 107/25
     *
     * a3 = 1/(1/4) + (4/5)/5
     *    = 4 + 4/25
     *    = 104/25
     */
    TestMath.assertValueCloseTo(Rational.of(4, 25), b3, "1E-20");
    TestMath.assertValueCloseTo(Rational.ONE, b4, "1E-20");
    TestMath.assertValueCloseTo(Rational.of(16, 25), a0, "1E-20");
    TestMath.assertValueCloseTo(Rational.of(76, 25), a1, "1E-20");
    TestMath.assertValueCloseTo(Rational.of(107, 25), a2, "1E-20");
    TestMath.assertValueCloseTo(Rational.of(104, 25), a3, "1E-20");
    TestMath.assertValueCloseTo(Rational.ONE, a4, "1E-20");
  }

  @Test
  void ventMass() {
    /*
     * Mv = 1 / (omegaB^2 * Cb)
     *
     * omegaB = 2
     * Cb     = 1/8
     *
     * Mv = 1 / (4 * 1/8)
     *    = 2
     */
    var omegaB = Rational.of(2);
    var boxCompliance = Rational.of(1, 8);

    var result = VentedEnclosureFormulas.ventMass(omegaB, boxCompliance);

    TestMath.assertValueCloseTo(Rational.of(2), result, "1E-20");
  }

  @Test
  void coefficientsMatchSmallEquation13ForLeakageLoss() {
    /*
     * Richard H. Small,
     * "Vented-Box Loudspeaker Systems -- Part I:
     * Small-Signal Analysis",
     * JAES Vol. 21, No. 5, June 1973.
     *
     * Eq. (13), specialized to leakage loss only.
     *
     * Normalized using x = f / Fs:
     *
     * denominator =
     *
     *   h^2
     *   + (h^2/Qts + h/Ql) s
     *   + (alpha + 1 + h^2 + h/(Ql*Qts)) s^2
     *   + (1/Qts + h/Ql) s^3
     *   + s^4
     *
     * Test values:
     *
     *   h     = 4/5
     *   alpha = 2
     *   Qts   = 1/4
     *   Ql    = 5
     *
     * Therefore:
     *
     *   a0 = 16/25
     *   a1 = 68/25
     *   a2 = 107/25
     *   a3 = 104/25
     *   a4 = 1
     */
    var h = new QFactor(Rational.of(4, 5));
    var alpha = new QFactor(Rational.of(2));
    var qts = new QFactor(Rational.of(1, 4));
    var qa = Parameters.<QFactor>missing();
    var ql = Parameters.supplied(new QFactor(Rational.of(5)));
    var qp = Parameters.<QFactor>missing();

    TestMath.assertValueCloseTo(Rational.of(16, 25), VentedEnclosureFormulas.a0(h, ql, qp), "1E-20");
    TestMath.assertValueCloseTo(Rational.of(68, 25), VentedEnclosureFormulas.a1(h, alpha, qts, qa, ql, qp), "1E-20");
    TestMath.assertValueCloseTo(Rational.of(107, 25), VentedEnclosureFormulas.a2(h, alpha, qts, qa, ql, qp), "1E-20");
    TestMath.assertValueCloseTo(Rational.of(104, 25), VentedEnclosureFormulas.a3(h, alpha, qts, qa, ql, qp), "1E-20");
    TestMath.assertValueCloseTo(Rational.ONE, VentedEnclosureFormulas.a4(qa, ql), "1E-20");
  }

  @Test
  void coefficientsMatchSmallEquation13ForLosslessEnclosure() {
    /*
     * Small Eq. (13), Ql -> infinity.
     *
     * h     = 4/5
     * alpha = 2
     * Qts   = 1/4
     *
     * denominator =
     *
     *   h^2
     *   + h^2/Qts s
     *   + (alpha + 1 + h^2) s^2
     *   + 1/Qts s^3
     *   + s^4
     *
     * Therefore:
     *
     *   a0 = 16/25
     *   a1 = 64/25
     *   a2 = 91/25
     *   a3 = 4
     *   a4 = 1
     */
    var h = new QFactor(Rational.of(4, 5));
    var alpha = new QFactor(Rational.of(2));
    var qts = new QFactor(Rational.of(1, 4));
    var qa = Parameters.<QFactor>missing();
    var ql = Parameters.<QFactor>missing();
    var qp = Parameters.<QFactor>missing();

    TestMath.assertValueCloseTo(Rational.of(16, 25), VentedEnclosureFormulas.a0(h, ql, qp), "1E-20");
    TestMath.assertValueCloseTo(Rational.of(64, 25), VentedEnclosureFormulas.a1(h, alpha, qts, qa, ql, qp), "1E-20");
    TestMath.assertValueCloseTo(Rational.of(91, 25), VentedEnclosureFormulas.a2(h, alpha, qts, qa, ql, qp), "1E-20");
    TestMath.assertValueCloseTo(Rational.of(4), VentedEnclosureFormulas.a3(h, alpha, qts, qa, ql, qp), "1E-20");
    TestMath.assertValueCloseTo(Rational.ONE, VentedEnclosureFormulas.a4(qa, ql), "1E-20");
  }

  @Test
  void leakageLossAddsExactlyTheTermsFromSmallEquation13() {
    /*
     * From Small Eq. (13), introducing finite Ql adds:
     *
     *   a1 += h / Ql
     *   a2 += h / (Ql * Qts)
     *   a3 += h / Ql
     *
     * while a0 and a4 remain unchanged.
     */
    var h = new QFactor(Rational.of(4, 5));
    var alpha = new QFactor(Rational.of(2));
    var qts = new QFactor(Rational.of(1, 4));
    var missing = Parameters.<QFactor>missing();
    var ql = Parameters.supplied(new QFactor(Rational.of(5)));
    var losslessA1 = VentedEnclosureFormulas.a1(h, alpha, qts, missing, missing, missing);
    var lossyA1 = VentedEnclosureFormulas.a1(h, alpha, qts, missing, ql, missing);
    var losslessA2 = VentedEnclosureFormulas.a2(h, alpha, qts, missing, missing, missing);
    var lossyA2 = VentedEnclosureFormulas.a2(h, alpha, qts, missing, ql, missing);
    var losslessA3 = VentedEnclosureFormulas.a3(h, alpha, qts, missing, missing, missing);
    var lossyA3 = VentedEnclosureFormulas.a3(h, alpha, qts, missing, ql, missing);

    TestMath.assertValueCloseTo(Rational.of(4, 25), lossyA1.subtract(losslessA1), "1E-20");
    TestMath.assertValueCloseTo(Rational.of(16, 25), lossyA2.subtract(losslessA2), "1E-20");
    TestMath.assertValueCloseTo(Rational.of(4, 25), lossyA3.subtract(losslessA3), "1E-20");
  }
}
