package org.enclosurefx.physics.sealed.calculations;

import java.util.ArrayList;

import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.physics.ExcursionResponse;
import org.enclosurefx.physics.ExcursionResponsePoint;
import org.enclosurefx.physics.ExcursionResult;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.sealed.EffectiveSealedEnclosureValues;

public final class SealedExcursionCalculator<T> {

  private final SealedDriverSmallSignalCalculator<T> smallSignalCalculator;
  private final FrequencySweepCalculator<T> sweepCalculator;

  public SealedExcursionCalculator(SealedDriverSmallSignalCalculator<T> smallSignalCalculator, FrequencySweepCalculator<T> sweepCalculator) {
    this.smallSignalCalculator = smallSignalCalculator;
    this.sweepCalculator = sweepCalculator;
  }

  public ExcursionResult calculate(EffectiveSealedEnclosureValues<T> values, Voltage voltage, FrequencySweep sweep) {
    var frequencies = sweepCalculator.calculate(sweep);

    var points = new ArrayList<ExcursionResponsePoint>(frequencies.size());

    for (var frequency : frequencies) {
      var state = smallSignalCalculator.calculate(values, frequency, voltage);

      points.add(new ExcursionResponsePoint(frequency, state.value().excursion()));
    }

    return new ExcursionResult(
        new ExcursionResponse(points),
        null);
  }
}
