package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.enclosurefx.physics.math.Complex.complex;

import java.math.BigDecimal;
import java.util.List;

import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.physics.math.Complex;
import org.enclosurefx.physics.math.ComplexMath;
import org.enclosurefx.physics.math.PolynomialMath;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.test.domain.TestDrivers;
import org.enclosurefx.test.math.TestMath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

final class Small1973PhysicalModelReferenceTest {

  /*
   * Independent Small reference parameters.
   *
   * Fs    = 51 Hz
   * Vas   = 48 L
   * Vb    = 24 L
   * Fb    = 40.8 Hz
   *
   * alpha = Vas / Vb = 2
   * h     = Fb / Fs  = 0.8
   * Qts   = 0.25
   */
  private static final BigDecimal FS =
      new BigDecimal("51");

  private static final BigDecimal ALPHA =
      new BigDecimal("2");

  private static final BigDecimal H =
      new BigDecimal("0.8");

  private static final BigDecimal QTS =
      new BigDecimal("0.25");

  /*
   * The analytical Small transfer and the independently constructed
   * physical lumped model are not numerically identical implementations.
   *
   * 5E-3 is comfortably above the residual difference between them while
   * remaining much smaller than the error caused by an incorrect leakage
   * model or by omitting leakage boundary flow.
   */
  private static final String PHYSICAL_EQUIVALENCE_TOLERANCE =
      "5E-3";

  private final ComplexMath<BigDecimal> complexMath =
      new ComplexMath<>(TestMath.EVALUATOR);

  private final PolynomialMath<BigDecimal> polynomialMath =
      new PolynomialMath<>(TestMath.EVALUATOR);

  private final VentedDriverSmallSignalCalculator<BigDecimal>
      smallSignalCalculator =
      new VentedDriverSmallSignalCalculator<>(
          TestMath.EVALUATOR);

  @Test
  void physicalDriverParametersMatchResolvedQes() {
    var values = leakageValues("5");
    var parameters = values.driver().parameters();

    var omegaS =
        TestMath.EVALUATOR.multiply(
            TestMath.EVALUATOR.apply(
                FormulaConstants.TWO_PI),
            parameters.fs());

    /*
     * Qes = omegaS * Mms * Re / Bl²
     */
    var physicalQes =
        TestMath.EVALUATOR.divide(
            TestMath.EVALUATOR.multiply(
                TestMath.EVALUATOR.multiply(
                    omegaS,
                    parameters.mms()),
                parameters.re()),
            TestMath.EVALUATOR.multiply(
                parameters.bl(),
                parameters.bl()));

    TestMath.assertBigDecimalCloseTo(
        parameters.qes(),
        physicalQes,
        "1E-18");
  }

  @Test
  void resolvesSmall1973LeakageReferenceCoefficients() {
    var values = leakageValues("5");

    /*
     * Independent golden reference from Small 1973:
     *
     * alpha = 2
     * h     = 4/5
     * Qts   = 1/4
     * Ql    = 5
     * Qa    = infinity
     * Qp    = infinity
     *
     * a0 = 16/25  = 0.64
     * a1 = 68/25  = 2.72
     * a2 = 107/25 = 4.28
     * a3 = 104/25 = 4.16
     * a4 = 1
     */
    TestMath.assertBigDecimalCloseTo(
        new BigDecimal("0.64"),
        values.a0(),
        "1E-18");

    TestMath.assertBigDecimalCloseTo(
        new BigDecimal("2.72"),
        values.a1(),
        "1E-18");

    TestMath.assertBigDecimalCloseTo(
        new BigDecimal("4.28"),
        values.a2(),
        "1E-18");

    TestMath.assertBigDecimalCloseTo(
        new BigDecimal("4.16"),
        values.a3(),
        "1E-18");

    TestMath.assertBigDecimalCloseTo(
        BigDecimal.ONE,
        values.a4(),
        "1E-18");
  }

  @ParameterizedTest(name = "Ql = {0}")
  @ValueSource(strings = {
      "2",
      "5",
      "10",
      "50"
  })
  void physicalModelMatchesSmallEquation13WithLeakageLoss(
      String qlValue) {

    var values = leakageValues(qlValue);
    var ql = new BigDecimal(qlValue);

    for (var frequencyHz : referenceFrequencies()) {
      var expected =
          small1973LeakageReference(
              normalizedFrequency(frequencyHz),
              ql);

      var actual =
          physicalTransfer(
              values,
              Frequency.hertz(frequencyHz),
              Voltage.volts("1"));

      assertComplexCloseTo(
          expected,
          actual,
          PHYSICAL_EQUIVALENCE_TOLERANCE,
          "Ql=" + qlValue
              + ", f=" + frequencyHz + " Hz");
    }
  }

  @Test
  void physicalModelMatchesSmallEquation13WithoutLosses() {
    var values = losslessValues();

    /*
     * Exactly Fb is excluded because the ideal lossless parallel
     * enclosure network is singular at resonance.
     */
    var frequencies = List.of(
        "12.75",   // 0.25 Fs
        "25.5",    // 0.50 Fs
        "51",      // 1.00 Fs
        "63.75",   // 1.25 Fs
        "102",     // 2.00 Fs
        "204");    // 4.00 Fs

    for (var frequencyHz : frequencies) {
      var expected =
          small1973LosslessReference(
              normalizedFrequency(frequencyHz));

      var actual =
          physicalTransfer(
              values,
              Frequency.hertz(frequencyHz),
              Voltage.volts("1"));

      assertComplexCloseTo(
          expected,
          actual,
          PHYSICAL_EQUIVALENCE_TOLERANCE,
          "lossless, f=" + frequencyHz + " Hz");
    }
  }

  /*
   * Small 1973 Eq. 13:
   *
   *                  s^4
   * G(s) = --------------------------
   *         a0+a1*s+a2*s²+a3*s³+s^4
   *
   * where:
   *
   *   s = j * f/Fs
   *
   * For Qa,Qp = infinity:
   *
   *   a0 = h²
   *
   *   a1 = h/Ql + h²/Qts
   *
   *   a2 = alpha + 1 + h²
   *        + h/(Ql*Qts)
   *
   *   a3 = 1/Qts + h/Ql
   *
   *   a4 = 1
   *
   * These coefficients are calculated here independently of the
   * production EffectiveVentedEnclosureValuesResolver.
   */
  private Complex<BigDecimal> small1973LeakageReference(
      BigDecimal x,
      BigDecimal ql) {

    var hSquared =
        H.multiply(
            H,
            DecimalMath.MC);

    var a0 =
        hSquared;

    var a1 =
        H.divide(
                ql,
                DecimalMath.MC)
            .add(
                hSquared.divide(
                    QTS,
                    DecimalMath.MC),
                DecimalMath.MC);

    var a2 =
        ALPHA
            .add(
                BigDecimal.ONE,
                DecimalMath.MC)
            .add(
                hSquared,
                DecimalMath.MC)
            .add(
                H.divide(
                    ql.multiply(
                        QTS,
                        DecimalMath.MC),
                    DecimalMath.MC),
                DecimalMath.MC);

    var a3 =
        BigDecimal.ONE
            .divide(
                QTS,
                DecimalMath.MC)
            .add(
                H.divide(
                    ql,
                    DecimalMath.MC),
                DecimalMath.MC);

    return fourthOrderHighPass(
        a0,
        a1,
        a2,
        a3,
        BigDecimal.ONE,
        x);
  }

  /*
   * Ql -> infinity gives:
   *
   *   a0 = h²
   *   a1 = h²/Qts
   *   a2 = alpha + 1 + h²
   *   a3 = 1/Qts
   *   a4 = 1
   */
  private Complex<BigDecimal> small1973LosslessReference(
      BigDecimal x) {

    var hSquared =
        H.multiply(
            H,
            DecimalMath.MC);

    var a0 =
        hSquared;

    var a1 =
        hSquared.divide(
            QTS,
            DecimalMath.MC);

    var a2 =
        ALPHA
            .add(
                BigDecimal.ONE,
                DecimalMath.MC)
            .add(
                hSquared,
                DecimalMath.MC);

    var a3 =
        BigDecimal.ONE.divide(
            QTS,
            DecimalMath.MC);

    return fourthOrderHighPass(
        a0,
        a1,
        a2,
        a3,
        BigDecimal.ONE,
        x);
  }

  private Complex<BigDecimal> fourthOrderHighPass(
      BigDecimal a0,
      BigDecimal a1,
      BigDecimal a2,
      BigDecimal a3,
      BigDecimal a4,
      BigDecimal x) {

    var numerator =
        polynomialMath.evaluateImaginary(
            List.of(
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ONE),
            x);

    var denominator =
        polynomialMath.evaluateImaginary(
            List.of(
                a0,
                a1,
                a2,
                a3,
                a4),
            x);

    return complexMath.divide(
        numerator,
        denominator);
  }

  /*
   * Physical lumped model:
   *
   *                       driver
   *                          |
   *                          v
   *                   enclosure node
   *                    /     |     \
   *                   /      |      \
   *          compliance   leakage    vent
   *                         |          |
   *                        Ul         Up
   *
   * Small's output is total volume velocity crossing the
   * enclosure boundary.
   *
   * With our flow-direction convention:
   *
   *   U0 = Ud - Up - Ul
   *
   * The pressure transfer is proportional to:
   *
   *   j * omega * U0
   *
   * With Le = 0 the high-frequency reference is:
   *
   *   Sd * Bl * V
   *   -----------
   *     Re * Mms
   *
   * Dividing by this gives the normalized physical transfer
   * corresponding to Small's G(s).
   */
  private Complex<BigDecimal> physicalTransfer(
      EffectiveVentedEnclosureValues<BigDecimal> values,
      Frequency frequency,
      Voltage voltage) {

    var state =
        smallSignalCalculator
            .calculate(
                values,
                frequency,
                voltage)
            .value();

    var driverVolumeVelocity =
        complex(
            TestMath.evaluate(
                state.driverVolumeVelocity()
                    .real()
                    .cubicMetresPerSecond()),
            TestMath.evaluate(
                state.driverVolumeVelocity()
                    .imaginary()
                    .cubicMetresPerSecond()));

    var portVolumeVelocity =
        complex(
            TestMath.evaluate(
                state.portVolumeVelocity()
                    .real()
                    .cubicMetresPerSecond()),
            TestMath.evaluate(
                state.portVolumeVelocity()
                    .imaginary()
                    .cubicMetresPerSecond()));

    var leakageVolumeVelocity =
        complex(
            TestMath.evaluate(
                state.leakageVolumeVelocity()
                    .real()
                    .cubicMetresPerSecond()),
            TestMath.evaluate(
                state.leakageVolumeVelocity()
                    .imaginary()
                    .cubicMetresPerSecond()));

    /*
     * Port and leakage flows are defined opposite to the
     * diaphragm volume-flow direction.
     *
     * U0 = Ud - Up - Ul
     */
    var boundaryVolumeVelocity =
        complexMath.subtract(
            complexMath.subtract(
                driverVolumeVelocity,
                portVolumeVelocity),
            leakageVolumeVelocity);

    var omega =
        TestMath.EVALUATOR.multiply(
            TestMath.EVALUATOR.apply(
                FormulaConstants.TWO_PI),
            TestMath.EVALUATOR.apply(
                frequency.hertz()));

    /*
     * j * omega * U
     *
     * j*w*(Ur + jUi)
     *
     * = -w*Ui + j*w*Ur
     */
    var volumeAcceleration =
        complex(
            TestMath.EVALUATOR.negate(
                TestMath.EVALUATOR.multiply(
                    omega,
                    boundaryVolumeVelocity.imaginary())),
            TestMath.EVALUATOR.multiply(
                omega,
                boundaryVolumeVelocity.real()));

    var parameters =
        values.driver().parameters();

    /*
     * High-frequency reference:
     *
     * Sd * Bl * V / (Re * Mms)
     */
    var reference =
        TestMath.EVALUATOR.divide(
            TestMath.EVALUATOR.multiply(
                TestMath.EVALUATOR.multiply(
                    parameters.sd(),
                    parameters.bl()),
                TestMath.EVALUATOR.apply(
                    voltage.volts())),
            TestMath.EVALUATOR.multiply(
                parameters.re(),
                parameters.mms()));

    return complexMath.scale(
        volumeAcceleration,
        TestMath.EVALUATOR.divide(
            TestMath.EVALUATOR.one(),
            reference));
  }

  private BigDecimal normalizedFrequency(
      String frequencyHz) {

    return new BigDecimal(frequencyHz)
        .divide(
            FS,
            DecimalMath.MC);
  }

  private List<String> referenceFrequencies() {
    return List.of(
        "12.75",   // 0.25 Fs
        "25.5",    // 0.50 Fs
        "40.8",    // 0.80 Fs = Fb
        "51",      // 1.00 Fs
        "63.75",   // 1.25 Fs
        "102",     // 2.00 Fs
        "204");    // 4.00 Fs
  }

  private static void assertComplexCloseTo(
      Complex<BigDecimal> expected,
      Complex<BigDecimal> actual,
      String tolerance,
      String description) {

    try {
      TestMath.assertBigDecimalCloseTo(
          expected.real(),
          actual.real(),
          tolerance);

      TestMath.assertBigDecimalCloseTo(
          expected.imaginary(),
          actual.imaginary(),
          tolerance);
    } catch (AssertionError error) {
      throw new AssertionError(
          description
              + ": expected=("
              + expected.real()
              + ", "
              + expected.imaginary()
              + "), actual=("
              + actual.real()
              + ", "
              + actual.imaginary()
              + ")",
          error);
    }
  }

  private EffectiveVentedEnclosureValues<BigDecimal>
  leakageValues(String ql) {

    var source =
        TestDrivers.smallReferenceDriver();

    var effectiveDriver =
        new EffectiveDriver(
            source.parameters(),
            source.limits(),
            source.characteristics());

    var resolver =
        new EffectiveVentedEnclosureValuesResolver<BigDecimal>(
            new ThieleSmallResolver(),
            TestMath.EVALUATOR);

    return resolver.resolve(
            effectiveDriver,
            Volume.litres("24"),
            Frequency.hertz("40.8"),
            Area.squareCentimetres("114"),
            missing(),                  // Qa = infinity
            supplied(QFactor.of(ql)),   // Ql
            missing())                  // Qp = infinity
        .orElseThrow();
  }

  private EffectiveVentedEnclosureValues<BigDecimal>
  losslessValues() {

    var source =
        TestDrivers.smallReferenceDriver();

    var effectiveDriver =
        new EffectiveDriver(
            source.parameters(),
            source.limits(),
            source.characteristics());

    var resolver =
        new EffectiveVentedEnclosureValuesResolver<BigDecimal>(
            new ThieleSmallResolver(),
            TestMath.EVALUATOR);

    return resolver.resolve(
            effectiveDriver,
            Volume.litres("24"),
            Frequency.hertz("40.8"),
            Area.squareCentimetres("114"),
            missing(),   // Qa = infinity
            missing(),   // Ql = infinity
            missing())   // Qp = infinity
        .orElseThrow();
  }
}
