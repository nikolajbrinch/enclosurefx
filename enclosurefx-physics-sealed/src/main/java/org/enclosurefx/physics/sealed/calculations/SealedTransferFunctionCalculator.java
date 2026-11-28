package org.enclosurefx.physics.sealed.calculations;

import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.calculations.FilterChainTransferFunctionCalculator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.physics.sealed.EffectiveSealedEnclosureValues;
import org.enclosurefx.physics.sealed.SealedTransferFunctionPoint;
import org.enclosurefx.physics.sealed.SealedTransferFunctionResponse;

/**
 * Complex sealed pressure response, normalized to unity in the lossless,
 * zero-inductance high-frequency limit. Uses exactly the same network as
 * impedance, SPL and excursion, including Re, Le, Rms, Bl, Qa and Ql.
 */
public final class SealedTransferFunctionCalculator<T> {

  private static final Voltage REFERENCE_VOLTAGE = Voltage.volts("1");

  private final FrequencySweepCalculator<T> sweepCalculator;
  private final SealedDriverSmallSignalCalculator<T> smallSignalCalculator;
  private final DriverExcitationCalculator<T> excitationCalculator;
  private final ValueEvaluator<T> evaluator;

  public SealedTransferFunctionCalculator(FrequencySweepCalculator<T> sweepCalculator, ValueEvaluator<T> evaluator) {
    this.sweepCalculator = sweepCalculator;
    this.smallSignalCalculator = new SealedDriverSmallSignalCalculator<>(evaluator);
    this.excitationCalculator = new DriverExcitationCalculator<>(
        new FilterChainTransferFunctionCalculator<>(evaluator), evaluator);
    this.evaluator = evaluator;
  }

  public SealedTransferFunctionResponse calculate(EffectiveSealedEnclosureValues<T> values, FrequencySweep sweep) {
    return calculate(values, List.of(), sweep);
  }

  public SealedTransferFunctionResponse calculate(
      EffectiveSealedEnclosureValues<T> values, List<Filter> filters, FrequencySweep sweep) {

    var points = new ArrayList<SealedTransferFunctionPoint>();
    var driver = values.driver();
    var twoPi = evaluator.apply(FormulaConstants.TWO_PI);

    for (var frequency : sweepCalculator.calculate(sweep)) {
      var excitation = excitationCalculator.calculate(REFERENCE_VOLTAGE, filters, frequency);
      var state = smallSignalCalculator.calculate(values, frequency, excitation);
      var velocity = state.value().velocity();
      var velocityReal = evaluator.apply(velocity.real().metresPerSecond());
      var velocityImaginary = evaluator.apply(velocity.imaginary().metresPerSecond());
      var omega = evaluator.multiply(twoPi, evaluator.apply(frequency.hertz()));

      // H = j*omega*Mms*Re*v / (Bl*Vin), where Vin = 1 V RMS.
      // At zero Le this reduces to the classical closed-box high-pass transfer.
      var factor = evaluator.divide(evaluator.multiply(
          evaluator.multiply(omega, driver.mms()), driver.re()), driver.bl());
      var responseReal = evaluator.negate(evaluator.multiply(factor, velocityImaginary));
      var responseImaginary = evaluator.multiply(factor, velocityReal);
      points.add(new SealedTransferFunctionPoint(frequency,
          new ComplexValue(evaluator.toValue(responseReal), evaluator.toValue(responseImaginary))));
    }

    return new SealedTransferFunctionResponse(points);
  }
}
