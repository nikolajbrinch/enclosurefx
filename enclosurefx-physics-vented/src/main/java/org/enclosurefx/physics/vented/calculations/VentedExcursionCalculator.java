package org.enclosurefx.physics.vented.calculations;

import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.ExcursionResponse;
import org.enclosurefx.physics.ExcursionResponseMetrics;
import org.enclosurefx.physics.ExcursionResponsePoint;
import org.enclosurefx.physics.ExcursionResult;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.analysis.MaximumResponseAnalyzer;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;

public final class VentedExcursionCalculator<T> {

  private static final Value SQRT_2 = Values.decimal("2").sqrt();

  private final VentedDriverSmallSignalCalculator<T> smallSignalCalculator;
  private final DriverExcitationCalculator<T> excitationCalculator;
  private final FrequencySweepCalculator<T> sweepCalculator;
  private final MaximumResponseAnalyzer<T, Length> responseAnavlyser;

  public VentedExcursionCalculator(VentedDriverSmallSignalCalculator<T> smallSignalCalculator,
      DriverExcitationCalculator<T> excitationCalculator, FrequencySweepCalculator<T> sweepCalculator, ValueEvaluator<T> evaluator) {
    this.smallSignalCalculator = smallSignalCalculator;
    this.excitationCalculator = excitationCalculator;
    this.sweepCalculator = sweepCalculator;
    this.responseAnavlyser = new MaximumResponseAnalyzer<>(evaluator, Length::metres);
  }

  public ExcursionResult calculate(EffectiveVentedEnclosureValues<T> values, Voltage voltage, List<Filter> filters,
      FrequencySweep sweep) {
    var frequencies = sweepCalculator.calculate(sweep);
    var points = new ArrayList<ExcursionResponsePoint>(frequencies.size());

    for (var frequency : frequencies) {
      var excitation = excitationCalculator.calculate(voltage, filters, frequency);
      var state = smallSignalCalculator.calculate(values, frequency, excitation);
      var rmsExcursion = state.value().excursion();
      var peakExcursion = Length.metres(rmsExcursion.metres().multiply(SQRT_2));

      points.add(new ExcursionResponsePoint(frequency, peakExcursion));
    }

    return new ExcursionResult(new ExcursionResponse(points),
        new ExcursionResponseMetrics(responseAnavlyser.analyze(points)));
  }
}
