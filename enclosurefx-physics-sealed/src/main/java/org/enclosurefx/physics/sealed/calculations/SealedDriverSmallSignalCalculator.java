package org.enclosurefx.physics.sealed.calculations;

import static org.enclosurefx.physics.math.Complex.complex;

import org.enclosurefx.domain.quantity.ComplexQuantity;
import org.enclosurefx.domain.quantity.Current;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Velocity;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.calculations.DriverElectromechanicalCalculator;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.physics.sealed.EffectiveSealedEnclosureValues;
import org.enclosurefx.physics.sealed.SealedDriverSmallSignalPoint;
import org.enclosurefx.physics.sealed.SealedDriverSmallSignalState;

public final class SealedDriverSmallSignalCalculator<T> {

  private final ValueEvaluator<T> evaluator;
  private final DriverElectromechanicalCalculator<T> electromechanicalCalculator;

  public SealedDriverSmallSignalCalculator(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
    this.electromechanicalCalculator = new DriverElectromechanicalCalculator<>(evaluator);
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
    var omega = evaluator.multiply(
        evaluator.apply(FormulaConstants.TWO_PI), evaluator.apply(frequency.hertz()));

    /*
     * Sealed enclosure network:
     *
     * Zc = Rab - j/(omega*Cb)
     * Ybox = Gl + 1/Zc
     * Zbox = 1/Ybox
     *
     * Qa is the series absorption resistance Rab; Ql is the
     * independent parallel leakage conductance Gl.
     */
    var complianceReactance = evaluator.divide(
        evaluator.one(), evaluator.multiply(omega, values.boxCompliance()));
    var complianceImpedanceMagnitudeSquared = evaluator.add(
        evaluator.square(values.boxAbsorptionResistance()),
        evaluator.square(complianceReactance));
    var boxAdmittanceReal = evaluator.add(
        values.boxLeakageConductance(),
        evaluator.divide(values.boxAbsorptionResistance(), complianceImpedanceMagnitudeSquared));
    var boxAdmittanceImaginary = evaluator.divide(
        complianceReactance, complianceImpedanceMagnitudeSquared);
    var boxAdmittanceMagnitudeSquared = evaluator.add(
        evaluator.square(boxAdmittanceReal), evaluator.square(boxAdmittanceImaginary));
    var boxImpedance = complex(
        evaluator.divide(boxAdmittanceReal, boxAdmittanceMagnitudeSquared),
        evaluator.negate(evaluator.divide(boxAdmittanceImaginary, boxAdmittanceMagnitudeSquared)));

    /*
     * Share the driver electromechanical calculation with vented:
     * Zm, Ze, voice-coil current and driver velocity must follow
     * the same physical equations in both enclosure models.
     */
    var state = electromechanicalCalculator.calculate(
        omega, driver.re(), driver.le(), driver.mms(), driver.cms(),
        driver.rms(), driver.bl(), boxImpedance,
        complex(evaluator.apply(voltage.real().volts()),
            evaluator.apply(voltage.imaginary().volts())));

    var impedance = state.electricalImpedance();
    var current = state.current();
    var velocity = state.driverVelocity();
    var excursion = evaluator.divide(
        evaluator.hypot(velocity.real(), velocity.imaginary()), omega);

    return new SealedDriverSmallSignalPoint(
        frequency,
        new SealedDriverSmallSignalState(
            new ComplexQuantity<>(
                Resistance.ohms(evaluator.toValue(impedance.real())),
                Resistance.ohms(evaluator.toValue(impedance.imaginary()))),
            new ComplexQuantity<>(
                Current.amperes(evaluator.toValue(current.real())),
                Current.amperes(evaluator.toValue(current.imaginary()))),
            new ComplexQuantity<>(
                Velocity.metresPerSecond(evaluator.toValue(velocity.real())),
                Velocity.metresPerSecond(evaluator.toValue(velocity.imaginary()))),
            Length.metres(evaluator.toValue(excursion))));
  }
}
