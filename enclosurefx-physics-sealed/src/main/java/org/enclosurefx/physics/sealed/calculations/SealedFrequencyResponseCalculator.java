package org.enclosurefx.physics.sealed.calculations;

import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.physics.calculations.FilterChainTransferFunctionCalculator;
import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencyResponse;
import org.enclosurefx.physics.FrequencyResponsePoint;
import org.enclosurefx.physics.FrequencyResponseResult;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.sealed.EffectiveSealedEnclosureValues;

public final class SealedFrequencyResponseCalculator<T> {

  private final FrequencySweepCalculator<T> sweepCalculator;
  private final ValueEvaluator<T> evaluator;
  private final FilterChainTransferFunctionCalculator<T> filterCalculator;

  public SealedFrequencyResponseCalculator(FrequencySweepCalculator<T> sweepCalculator, ValueEvaluator<T> evaluator) {
    this.sweepCalculator = sweepCalculator;
    this.evaluator = evaluator;
    this.filterCalculator = new FilterChainTransferFunctionCalculator<>(evaluator);
  }

  public FrequencyResponseResult calculate(EffectiveSealedEnclosureValues<T> values, FrequencySweep sweep) {
    return calculate(values, List.of(), sweep);
  }

  public FrequencyResponseResult calculate(EffectiveSealedEnclosureValues<T> values, List<Filter> filters, FrequencySweep sweep) {
    var fcHz = values.systemResonance();
    var qtc = values.qtc();

    var frequencies = sweepCalculator.calculate(sweep);

    var points = new ArrayList<FrequencyResponsePoint>(frequencies.size());

    for (var frequency : frequencies) {
      var frequencyHz = evaluator.apply(frequency.hertz());
      var r = evaluator.divide(frequencyHz, fcHz);
      var r2 = evaluator.square(r);
      var r4 = evaluator.square(r2);
      var qtcSquared = evaluator.square(qtc);
      var oneMinusR2 = evaluator.subtract(evaluator.one(), r2);
      var magnitudeSquared = evaluator.divide(r4, evaluator.add(evaluator.square(oneMinusR2), evaluator.divide(r2, qtcSquared)));
      var filterTransfer = filterCalculator.calculate(filters, frequency);
      var filterReal = evaluator.apply(filterTransfer.real());
      var filterImaginary = evaluator.apply(filterTransfer.imaginary());
      var filterMagnitudeSquared = evaluator.add(evaluator.square(filterReal), evaluator.square(filterImaginary));
      var magnitudeDb = evaluator.multiply(evaluator.ten(),
          evaluator.log10(evaluator.multiply(magnitudeSquared, filterMagnitudeSquared)));

      points.add(new FrequencyResponsePoint(frequency, new Decibel(evaluator.toValue(magnitudeDb))));
    }

    return new FrequencyResponseResult(
        new FrequencyResponse(points),
        null);
  }
}
