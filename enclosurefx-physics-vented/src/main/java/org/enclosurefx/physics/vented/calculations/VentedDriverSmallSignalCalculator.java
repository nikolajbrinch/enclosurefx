package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.physics.math.Complex.complex;

import org.enclosurefx.domain.quantity.ComplexQuantity;
import org.enclosurefx.domain.quantity.Current;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Velocity;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.VolumeVelocity;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.calculations.DriverElectromechanicalCalculator;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.physics.math.ComplexMath;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.physics.vented.VentedSmallSignalPoint;
import org.enclosurefx.physics.vented.VentedSmallSignalState;

public final class VentedDriverSmallSignalCalculator<T> {

  private final ValueEvaluator<T> evaluator;
  private final ComplexMath<T> complexMath;
  private final VentedEnclosureNetworkCalculator<T> enclosureNetworkCalculator;
  private final DriverElectromechanicalCalculator<T> electromechanicalCalculator;

  public VentedDriverSmallSignalCalculator(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
    this.complexMath = new ComplexMath<>(evaluator);
    this.enclosureNetworkCalculator = new VentedEnclosureNetworkCalculator<>(evaluator);
    this.electromechanicalCalculator = new DriverElectromechanicalCalculator<>(evaluator);
  }

  public VentedSmallSignalPoint calculate(EffectiveVentedEnclosureValues<T> values, Frequency frequency, Voltage voltage) {

    return calculate(values, frequency, new ComplexQuantity<>(voltage, Voltage.volts("0")));
  }

  public VentedSmallSignalPoint calculate(EffectiveVentedEnclosureValues<T> values, Frequency frequency, ComplexQuantity<Voltage> voltage) {
    var parameters = values.driver().parameters();

    var twoPi = evaluator.apply(FormulaConstants.TWO_PI);
    var frequencyHz = evaluator.apply(frequency.hertz());
    var voltageComplex = complex(evaluator.apply(voltage.real().volts()), evaluator.apply(voltage.imaginary().volts()));
    var sd = parameters.sd();
    var portArea = values.portArea();
    var omega = evaluator.multiply(twoPi, frequencyHz);

    /*
     * ---------------------------------------------------------
     * ENCLOSURE NETWORK
     * ---------------------------------------------------------
     *
     * Produces:
     *
     *   Zv   = vent impedance
     *   Zbox = enclosure load seen by the driver
     */
    var enclosure = enclosureNetworkCalculator.calculate(omega, values.boxCompliance(), values.ventMass(), values.boxAbsorptionResistance(),
        values.boxLeakageConductance(), values.ventResistance());
    var ventImpedance = enclosure.ventImpedance();
    var boxImpedance = enclosure.boxImpedance();

    /*
     * ---------------------------------------------------------
     * DRIVER ELECTROMECHANICAL NETWORK
     * ---------------------------------------------------------
     *
     * Uses the enclosure impedance as the mechanical load.
     *
     * Produces:
     *
     *   Zm = mechanical impedance
     *   Ze = electrical impedance
     *   I  = voice-coil current
     *   vd = driver velocity
     */
    var electromechanical = electromechanicalCalculator.calculate(omega, parameters.re(), parameters.le(), parameters.mms(),
        parameters.cms(), parameters.rms(), parameters.bl(), boxImpedance, voltageComplex);
    var electricalImpedance = electromechanical.electricalImpedance();
    var current = electromechanical.current();
    var driverVelocity = electromechanical.driverVelocity();

    /*
     * ---------------------------------------------------------
     * ENCLOSURE FORCE
     * ---------------------------------------------------------
     *
     * Fbox = Zbox * vd
     */
    var boxForce = complexMath.multiply(boxImpedance, driverVelocity);

    /*
     * ---------------------------------------------------------
     * REFERRED VENT VELOCITY
     * ---------------------------------------------------------
     *
     * vv' = Fbox / Zv
     */
    var ventVelocityReferred = complexMath.divide(boxForce, ventImpedance);

    /*
     * ---------------------------------------------------------
     * ACTUAL PORT PARTICLE VELOCITY
     * ---------------------------------------------------------
     *
     * Sd * vv' = Sp * vp
     *
     * therefore:
     *
     * vp = vv' * Sd / Sp
     */
    var portVelocityScale = evaluator.divide(sd, portArea);
    var portVelocity = complexMath.scale(ventVelocityReferred, portVelocityScale);

    /*
     * ---------------------------------------------------------
     * DRIVER VOLUME VELOCITY
     * ---------------------------------------------------------
     *
     * Ud = Sd * vd
     */
    var driverVolumeVelocity = complexMath.scale(driverVelocity, sd);

    var leakageVelocityReferred =
        complexMath.scale(
            boxForce,
            values.boxLeakageConductance());

    var leakageVolumeVelocity =
        complexMath.scale(
            leakageVelocityReferred,
            sd);

    /*
     * ---------------------------------------------------------
     * PORT VOLUME VELOCITY
     * ---------------------------------------------------------
     *
     * Up = Sp * vp
     */
    var portVolumeVelocity = complexMath.scale(portVelocity, portArea);

    /*
     * ---------------------------------------------------------
     * DRIVER EXCURSION
     * ---------------------------------------------------------
     *
     * v = j*w*x
     *
     * therefore:
     *
     * |x| = |v| / w
     */
    var driverVelocityMagnitude = evaluator.hypot(driverVelocity.real(), driverVelocity.imaginary());

    var excursion = evaluator.divide(driverVelocityMagnitude, omega);

    return new VentedSmallSignalPoint(frequency, new VentedSmallSignalState(
        new ComplexQuantity<>(Resistance.ohms(evaluator.toValue(electricalImpedance.real())),
            Resistance.ohms(evaluator.toValue(electricalImpedance.imaginary()))),
        new ComplexQuantity<>(Current.amperes(evaluator.toValue(current.real())), Current.amperes(evaluator.toValue(current.imaginary()))),
        new ComplexQuantity<>(Velocity.metresPerSecond(evaluator.toValue(driverVelocity.real())),
            Velocity.metresPerSecond(evaluator.toValue(driverVelocity.imaginary()))),
        new ComplexQuantity<>(VolumeVelocity.cubicMetresPerSecond(evaluator.toValue(driverVolumeVelocity.real())),
            VolumeVelocity.cubicMetresPerSecond(evaluator.toValue(driverVolumeVelocity.imaginary()))),
        new ComplexQuantity<>(Velocity.metresPerSecond(evaluator.toValue(portVelocity.real())),
            Velocity.metresPerSecond(evaluator.toValue(portVelocity.imaginary()))),
        new ComplexQuantity<>(VolumeVelocity.cubicMetresPerSecond(evaluator.toValue(portVolumeVelocity.real())),
            VolumeVelocity.cubicMetresPerSecond(evaluator.toValue(portVolumeVelocity.imaginary()))),
        new ComplexQuantity<>(VolumeVelocity.cubicMetresPerSecond(evaluator.toValue(leakageVolumeVelocity.real())),
            VolumeVelocity.cubicMetresPerSecond(evaluator.toValue(leakageVolumeVelocity.imaginary()))),
        Length.metres(evaluator.toValue(excursion))));
  }
}
