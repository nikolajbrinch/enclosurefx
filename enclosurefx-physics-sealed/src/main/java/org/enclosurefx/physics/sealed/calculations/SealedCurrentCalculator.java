package org.enclosurefx.physics.sealed.calculations;

import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.quantity.Current;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.CurrentResponse;
import org.enclosurefx.physics.CurrentResponsePoint;
import org.enclosurefx.physics.CurrentResult;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.sealed.EffectiveSealedEnclosureValues;

public final class SealedCurrentCalculator<T> {

  private final SealedDriverSmallSignalCalculator<T> smallSignalCalculator;
  private final DriverExcitationCalculator<T> excitationCalculator;
  private final FrequencySweepCalculator<T> sweepCalculator;
  private final ValueEvaluator<T> evaluator;

  public SealedCurrentCalculator(
      SealedDriverSmallSignalCalculator<T> smallSignalCalculator,
      DriverExcitationCalculator<T> excitationCalculator,
      FrequencySweepCalculator<T> sweepCalculator,
      ValueEvaluator<T> evaluator) {

    this.smallSignalCalculator = smallSignalCalculator;
    this.excitationCalculator = excitationCalculator;
    this.sweepCalculator = sweepCalculator;
    this.evaluator = evaluator;
  }

  public CurrentResult calculate(
      EffectiveSealedEnclosureValues<T> values,
      Voltage voltage,
      List<Filter> filters,
      FrequencySweep sweep) {

    var frequencies = sweepCalculator.calculate(sweep);
    var points = new ArrayList<CurrentResponsePoint>(frequencies.size());

    for (var frequency : frequencies) {
      var excitation = excitationCalculator.calculate(
          voltage,
          filters,
          frequency);

      var state = smallSignalCalculator.calculate(
          values,
          frequency,
          excitation);

      var current = state.value().current();

      var magnitude = evaluator.hypot(
          evaluator.apply(current.real().amperes()),
          evaluator.apply(current.imaginary().amperes()));

      points.add(new CurrentResponsePoint(
          frequency,
          Current.amperes(evaluator.toValue(magnitude))));
    }

    return new CurrentResult(
        new CurrentResponse(points),
        null);
  }
}
