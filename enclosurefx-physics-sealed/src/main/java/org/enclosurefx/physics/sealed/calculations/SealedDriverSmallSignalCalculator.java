package org.enclosurefx.physics.sealed.calculations;

import org.enclosurefx.domain.quantity.ComplexQuantity;
import org.enclosurefx.domain.quantity.Current;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Velocity;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.physics.sealed.EffectiveSealedEnclosureValues;
import org.enclosurefx.physics.sealed.SealedDriverSmallSignalPoint;
import org.enclosurefx.physics.sealed.SealedDriverSmallSignalState;

public final class SealedDriverSmallSignalCalculator<T> {

  private final ValueEvaluator<T> evaluator;

  public SealedDriverSmallSignalCalculator(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
  }

  public SealedDriverSmallSignalPoint calculate(
      EffectiveSealedEnclosureValues<T> values,
      Frequency frequency,
      Voltage voltage) {

    return calculate(
        values,
        frequency,
        new ComplexQuantity<>(voltage, Voltage.volts("0")));
  }

  public SealedDriverSmallSignalPoint calculate(
      EffectiveSealedEnclosureValues<T> values,
      Frequency frequency,
      ComplexQuantity<Voltage> voltage) {

    var driver = values.driver();

    var frequencyHz = evaluator.apply(frequency.hertz());
    var twoPi = evaluator.apply(FormulaConstants.TWO_PI);

    var voltageReal = evaluator.apply(voltage.real().volts());
    var voltageImaginary = evaluator.apply(voltage.imaginary().volts());

    var re = driver.re();
    var le = driver.le();
    var mms = driver.mms();
    var cms = driver.cms();
    var rms = driver.rms();
    var bl = driver.bl();

    var boxCompliance = values.boxCompliance();
    var absorptionResistance = values.boxAbsorptionResistance();
    var leakageConductance = values.boxLeakageConductance();

    var omega = evaluator.multiply(twoPi, frequencyHz);

    // Cb and Rab in series, with independent leakage Gl in parallel.
    // Zc = Rab - j/(omega*Cb), Yb = Gl + 1/Zc, Zb = 1/Yb.
    var complianceReactance = evaluator.divide(evaluator.one(), evaluator.multiply(omega, boxCompliance));
    var complianceImpedanceMagnitudeSquared = evaluator.add(
        evaluator.square(absorptionResistance), evaluator.square(complianceReactance));
    var boxAdmittanceReal = evaluator.add(leakageConductance,
        evaluator.divide(absorptionResistance, complianceImpedanceMagnitudeSquared));
    var boxAdmittanceImaginary = evaluator.divide(complianceReactance, complianceImpedanceMagnitudeSquared);
    var boxAdmittanceMagnitudeSquared = evaluator.add(
        evaluator.square(boxAdmittanceReal), evaluator.square(boxAdmittanceImaginary));
    var boxImpedanceReal = evaluator.divide(boxAdmittanceReal, boxAdmittanceMagnitudeSquared);
    var boxImpedanceImaginary = evaluator.negate(
        evaluator.divide(boxAdmittanceImaginary, boxAdmittanceMagnitudeSquared));

    /*
     * ---------------------------------------------------------
     * DRIVER MECHANICAL IMPEDANCE
     * ---------------------------------------------------------
     *
     * Zm =
     *     Rms
     *   + j*w*Mms
     *   + 1/(j*w*Cms)
     *   + Zb
     */
    var suspensionReactance = evaluator.divide(
        evaluator.one(),
        evaluator.multiply(omega, cms));

    var mechanicalReal = evaluator.add(
        rms,
        boxImpedanceReal);

    var mechanicalImaginary = evaluator.add(
        evaluator.subtract(
            evaluator.multiply(omega, mms),
            suspensionReactance),
        boxImpedanceImaginary);

    var mechanicalMagnitudeSquared = evaluator.add(
        evaluator.square(mechanicalReal),
        evaluator.square(mechanicalImaginary));

    /*
     * ---------------------------------------------------------
     * MOTIONAL ELECTRICAL IMPEDANCE
     * ---------------------------------------------------------
     *
     * Zmot = Bl² / Zm
     */
    var blSquared = evaluator.square(bl);

    var motionalReal = evaluator.divide(
        evaluator.multiply(blSquared, mechanicalReal),
        mechanicalMagnitudeSquared);

    var motionalImaginary = evaluator.divide(
        evaluator.negate(
            evaluator.multiply(blSquared, mechanicalImaginary)),
        mechanicalMagnitudeSquared);

    /*
     * ---------------------------------------------------------
     * TOTAL ELECTRICAL IMPEDANCE
     * ---------------------------------------------------------
     *
     * Ze = Re + j*w*Le + Zmot
     */
    var impedanceReal = evaluator.add(
        re,
        motionalReal);

    var impedanceImaginary = evaluator.add(
        evaluator.multiply(omega, le),
        motionalImaginary);

    var impedanceMagnitudeSquared = evaluator.add(
        evaluator.square(impedanceReal),
        evaluator.square(impedanceImaginary));

    /*
     * ---------------------------------------------------------
     * VOICE-COIL CURRENT
     * ---------------------------------------------------------
     *
     * I = U / Ze
     *
     * (Ur + jUi) / (R + jX)
     *
     * Ir = (Ur*R + Ui*X) / |Ze|²
     * Ii = (Ui*R - Ur*X) / |Ze|²
     */
    var currentReal = evaluator.divide(
        evaluator.add(
            evaluator.multiply(voltageReal, impedanceReal),
            evaluator.multiply(voltageImaginary, impedanceImaginary)),
        impedanceMagnitudeSquared);

    var currentImaginary = evaluator.divide(
        evaluator.subtract(
            evaluator.multiply(voltageImaginary, impedanceReal),
            evaluator.multiply(voltageReal, impedanceImaginary)),
        impedanceMagnitudeSquared);

    /*
     * ---------------------------------------------------------
     * ELECTROMAGNETIC FORCE
     * ---------------------------------------------------------
     *
     * F = Bl * I
     */
    var forceReal = evaluator.multiply(
        bl,
        currentReal);

    var forceImaginary = evaluator.multiply(
        bl,
        currentImaginary);

    /*
     * ---------------------------------------------------------
     * DRIVER VELOCITY
     * ---------------------------------------------------------
     *
     * v = F / Zm
     */
    var velocityReal = evaluator.divide(
        evaluator.add(
            evaluator.multiply(forceReal, mechanicalReal),
            evaluator.multiply(forceImaginary, mechanicalImaginary)),
        mechanicalMagnitudeSquared);

    var velocityImaginary = evaluator.divide(
        evaluator.subtract(
            evaluator.multiply(forceImaginary, mechanicalReal),
            evaluator.multiply(forceReal, mechanicalImaginary)),
        mechanicalMagnitudeSquared);

    /*
     * ---------------------------------------------------------
     * DRIVER EXCURSION
     * ---------------------------------------------------------
     *
     * |x| = |v| / w
     */
    var velocityMagnitude = evaluator.hypot(
        velocityReal,
        velocityImaginary);

    var excursionMetres = evaluator.divide(
        velocityMagnitude,
        omega);

    return new SealedDriverSmallSignalPoint(
        frequency,
        new SealedDriverSmallSignalState(
            new ComplexQuantity<>(
                Resistance.ohms(evaluator.toValue(impedanceReal)),
                Resistance.ohms(evaluator.toValue(impedanceImaginary))),
            new ComplexQuantity<>(
                Current.amperes(evaluator.toValue(currentReal)),
                Current.amperes(evaluator.toValue(currentImaginary))),
            new ComplexQuantity<>(
                Velocity.metresPerSecond(evaluator.toValue(velocityReal)),
                Velocity.metresPerSecond(evaluator.toValue(velocityImaginary))),
            Length.metres(evaluator.toValue(excursionMetres))));
  }
}
