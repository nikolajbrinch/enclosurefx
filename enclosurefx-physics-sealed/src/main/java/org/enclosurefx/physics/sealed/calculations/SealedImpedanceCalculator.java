package org.enclosurefx.physics.sealed.calculations;

import java.util.ArrayList;

import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.ImpedanceResponse;
import org.enclosurefx.physics.ImpedanceResponsePoint;
import org.enclosurefx.physics.ImpedanceResult;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.sealed.EffectiveSealedEnclosureValues;

public final class SealedImpedanceCalculator<T> {

  private final SealedDriverSmallSignalCalculator<T> smallSignalCalculator;
  private final FrequencySweepCalculator<T> sweepCalculator;
  private final ValueEvaluator<T> evaluator;

  public SealedImpedanceCalculator(SealedDriverSmallSignalCalculator<T> smallSignalCalculator, FrequencySweepCalculator<T> sweepCalculator,
      ValueEvaluator<T> evaluator) {
    this.smallSignalCalculator = smallSignalCalculator;
    this.sweepCalculator = sweepCalculator;
    this.evaluator = evaluator;
  }

  /**
   * Electrical impedance is a passive property, independent of drive voltage.
   * Keep the voltage overload for existing callers while using a zero-excitation
   * small-signal state to evaluate the passive network.
   */
  public ImpedanceResult calculate(EffectiveSealedEnclosureValues<T> values, FrequencySweep sweep) {
    return calculate(values, Voltage.volts("0"), sweep);
  }

  public ImpedanceResult calculate(EffectiveSealedEnclosureValues<T> values, Voltage voltage, FrequencySweep sweep) {
    var frequencies = sweepCalculator.calculate(sweep);

    var points = new ArrayList<ImpedanceResponsePoint>(frequencies.size());

    for (var frequency : frequencies) {
      var state = smallSignalCalculator.calculate(values, frequency, voltage);
      var impedance = state.value().impedance();
      var magnitude = evaluator.hypot(evaluator.apply(impedance.real().ohms()), evaluator.apply(impedance.imaginary().ohms()));

      points.add(new ImpedanceResponsePoint(frequency, Resistance.ohms(evaluator.toValue(magnitude))));
    }

    return new ImpedanceResult(
        new ImpedanceResponse(points),
        null);
  }
}
