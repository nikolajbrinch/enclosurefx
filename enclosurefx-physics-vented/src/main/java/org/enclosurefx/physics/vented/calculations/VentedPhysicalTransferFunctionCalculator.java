package org.enclosurefx.physics.vented.calculations;

import java.util.ArrayList;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.physics.math.Complex;
import org.enclosurefx.physics.math.ComplexMath;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.physics.vented.VentedTransferFunctionPoint;
import org.enclosurefx.physics.vented.VentedTransferFunctionResponse;

import static org.enclosurefx.physics.math.Complex.complex;

/**
 * Normalized physical vented-box transfer including electrical inductance.
 *
 * The polynomial Small transfer is retained separately in
 * {@link VentedTransferFunctionCalculator} for idealized reference comparisons.
 * Both use the same flow convention: Uout = Ud - Up - Uleak.
 */
public final class VentedPhysicalTransferFunctionCalculator<T> {

  private static final Voltage REFERENCE_VOLTAGE = Voltage.volts("1");

  private final VentedDriverSmallSignalCalculator<T> smallSignalCalculator;
  private final FrequencySweepCalculator<T> sweepCalculator;
  private final ValueEvaluator<T> evaluator;
  private final ComplexMath<T> complexMath;

  public VentedPhysicalTransferFunctionCalculator(
      VentedDriverSmallSignalCalculator<T> smallSignalCalculator,
      FrequencySweepCalculator<T> sweepCalculator,
      ValueEvaluator<T> evaluator) {
    this.smallSignalCalculator = smallSignalCalculator;
    this.sweepCalculator = sweepCalculator;
    this.evaluator = evaluator;
    this.complexMath = new ComplexMath<>(evaluator);
  }

  public VentedTransferFunctionResponse calculate(EffectiveVentedEnclosureValues<T> values, FrequencySweep sweep) {
    var driver = values.driver().parameters();
    var points = new ArrayList<VentedTransferFunctionPoint>();
    var twoPi = evaluator.apply(FormulaConstants.TWO_PI);

    for (var frequency : sweepCalculator.calculate(sweep)) {
      var state = smallSignalCalculator.calculate(values, frequency, REFERENCE_VOLTAGE).value();
      var ud = volumeVelocity(state.driverVolumeVelocity());
      var up = volumeVelocity(state.portVolumeVelocity());
      var ul = volumeVelocity(state.leakageVolumeVelocity());
      var boundaryFlow = complexMath.subtract(complexMath.subtract(ud, up), ul);

      var omega = evaluator.multiply(twoPi, evaluator.apply(frequency.hertz()));
      // H = j*omega*(Ud - Up - Uleak)*Mms*Re/(Sd*Bl*Vin), Vin=1 V RMS.
      var factor = evaluator.divide(evaluator.multiply(
          evaluator.multiply(omega, driver.mms()), driver.re()),
          evaluator.multiply(driver.sd(), driver.bl()));
      var response = complex(
          evaluator.negate(evaluator.multiply(factor, boundaryFlow.imaginary())),
          evaluator.multiply(factor, boundaryFlow.real()));

      points.add(new VentedTransferFunctionPoint(frequency, complexMath.toValue(response)));
    }

    return new VentedTransferFunctionResponse(points);
  }

  private Complex<T> volumeVelocity(org.enclosurefx.domain.quantity.ComplexQuantity<org.enclosurefx.domain.quantity.VolumeVelocity> velocity) {
    return complex(evaluator.apply(velocity.real().cubicMetresPerSecond()),
        evaluator.apply(velocity.imaginary().cubicMetresPerSecond()));
  }
}
