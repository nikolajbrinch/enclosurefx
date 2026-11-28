package org.enclosurefx.physics.sealed.calculations;

import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.math.Values;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;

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
  private final DriverExcitationCalculator<T> excitationCalculator;

  public SealedExcursionCalculator(SealedDriverSmallSignalCalculator<T> smallSignalCalculator, FrequencySweepCalculator<T> sweepCalculator,
      DriverExcitationCalculator<T> excitationCalculator) {
    this.smallSignalCalculator = smallSignalCalculator;
    this.sweepCalculator = sweepCalculator;
    this.excitationCalculator = excitationCalculator;
  }

  public ExcursionResult calculate(EffectiveSealedEnclosureValues<T> values, Voltage voltage, FrequencySweep sweep) {
    return calculate(values, voltage, List.of(), sweep);
  }

  public ExcursionResult calculate(EffectiveSealedEnclosureValues<T> values, Voltage voltage, List<Filter> filters, FrequencySweep sweep) {
    var frequencies = sweepCalculator.calculate(sweep);

    var points = new ArrayList<ExcursionResponsePoint>(frequencies.size());

    for (var frequency : frequencies) {
      var excitation = excitationCalculator.calculate(voltage, filters, frequency);
      var state = smallSignalCalculator.calculate(values, frequency, excitation);
      var peak = Length.metres(state.value().excursion().metres().multiply(Values.decimal("2").sqrt()));

      points.add(new ExcursionResponsePoint(frequency, peak));
    }

    return new ExcursionResult(
        new ExcursionResponse(points),
        null);
  }
}
