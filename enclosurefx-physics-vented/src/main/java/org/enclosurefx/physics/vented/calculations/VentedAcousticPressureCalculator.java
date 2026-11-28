package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.physics.math.Complex.complex;

import org.enclosurefx.domain.quantity.ComplexQuantity;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Pressure;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.formulas.AcousticConstants;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.physics.math.ComplexMath;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.physics.vented.VentedAcousticPressurePoint;
import org.enclosurefx.physics.vented.formulas.VentedAcousticFormulas;

public final class VentedAcousticPressureCalculator<T> {

  private static final Length REFERENCE_DISTANCE = Length.metres("1");

  private final VentedDriverSmallSignalCalculator<T> smallSignalCalculator;
  private final ValueEvaluator<T> evaluator;
  private final ComplexMath<T> complexMath;

  public VentedAcousticPressureCalculator(VentedDriverSmallSignalCalculator<T> smallSignalCalculator, ValueEvaluator<T> evaluator) {
    this.smallSignalCalculator = smallSignalCalculator;
    this.evaluator = evaluator;
    this.complexMath = new ComplexMath<>(evaluator);
  }

  public VentedAcousticPressurePoint calculate(EffectiveVentedEnclosureValues<T> values, Frequency frequency, Voltage voltage) {
    return calculate(values, frequency, new ComplexQuantity<>(voltage, Voltage.volts("0")));
  }

  public VentedAcousticPressurePoint calculate(
      EffectiveVentedEnclosureValues<T> values, Frequency frequency, ComplexQuantity<Voltage> voltage) {
    var state = smallSignalCalculator.calculate(values, frequency, voltage).value();

    var driverVolumeVelocity = state.driverVolumeVelocity();
    var portVolumeVelocity = state.portVolumeVelocity();
    var leakageVolumeVelocity = state.leakageVolumeVelocity();

    /*
     * The port volume velocity in the enclosure equivalent circuit
     * uses the enclosure-side reference direction.
     *
     * Acoustic radiation uses outward volume velocity as the positive
     * reference direction for both driver and port.
     *
     * Therefore:
     *
     *   Uacoustic = Ud - Up - Uleak
     */
    var acousticVolumeVelocity = VentedAcousticFormulas.totalBoundaryVolumeVelocity(complexMath,
        complex(evaluator.apply(driverVolumeVelocity.real().cubicMetresPerSecond()),
            evaluator.apply(driverVolumeVelocity.imaginary().cubicMetresPerSecond())),
        complex(evaluator.apply(portVolumeVelocity.real().cubicMetresPerSecond()),
            evaluator.apply(portVolumeVelocity.imaginary().cubicMetresPerSecond())),
        complex(evaluator.apply(leakageVolumeVelocity.real().cubicMetresPerSecond()),
            evaluator.apply(leakageVolumeVelocity.imaginary().cubicMetresPerSecond())));
    var volumeVelocityReal = acousticVolumeVelocity.real();
    var volumeVelocityImaginary = acousticVolumeVelocity.imaginary();

    /*
     * Angular frequency:
     *
     *   omega = 2*pi*f
     */
    var twoPi = evaluator.apply(FormulaConstants.TWO_PI);
    var omega = evaluator.multiply(twoPi, evaluator.apply(frequency.hertz()));

    /*
     * Half-space monopole far-field pressure:
     *
     *                 j * omega * rho
     *   p(r, f) = ----------------------- U(f)
     *                    2 * pi * r
     *
     * where:
     *
     *   U = Ur + j*Ui
     *
     * Multiplication by j gives:
     *
     *   jU = -Ui + j*Ur
     *
     * Therefore:
     *
     *   Re(p) = -k * Ui
     *   Im(p) =  k * Ur
     *
     * with:
     *
     *       omega * rho
     *   k = -----------
     *        2*pi*r
     */
    var airDensity = evaluator.apply(AcousticConstants.AIR_DENSITY.kilogramsPerCubicMetre());
    var distance = evaluator.apply(REFERENCE_DISTANCE.metres());
    var pressureFactor = evaluator.divide(evaluator.multiply(omega, airDensity), evaluator.multiply(twoPi, distance));
    var pressureReal = evaluator.negate(evaluator.multiply(pressureFactor, volumeVelocityImaginary));
    var pressureImaginary = evaluator.multiply(pressureFactor, volumeVelocityReal);

    return new VentedAcousticPressurePoint(frequency,
        new ComplexQuantity<>(Pressure.pascals(evaluator.toValue(pressureReal)), Pressure.pascals(evaluator.toValue(pressureImaginary))));
  }
}
