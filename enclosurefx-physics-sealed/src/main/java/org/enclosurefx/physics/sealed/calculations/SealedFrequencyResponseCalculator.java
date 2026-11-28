package org.enclosurefx.physics.sealed.calculations;

import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencyResponse;
import org.enclosurefx.physics.FrequencyResponsePoint;
import org.enclosurefx.physics.FrequencyResponseResult;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.sealed.EffectiveSealedEnclosureValues;

/**
 * Sealed magnitude response uses the same complex physical transfer as group delay.
 * In particular, box losses must not be approximated independently via Qtc.
 */
public final class SealedFrequencyResponseCalculator<T> {

  private final SealedTransferFunctionCalculator<T> transferCalculator;
  private final ValueEvaluator<T> evaluator;

  public SealedFrequencyResponseCalculator(FrequencySweepCalculator<T> sweepCalculator, ValueEvaluator<T> evaluator) {
    this(new SealedTransferFunctionCalculator<>(sweepCalculator, evaluator), evaluator);
  }

  public SealedFrequencyResponseCalculator(SealedTransferFunctionCalculator<T> transferCalculator,
      ValueEvaluator<T> evaluator) {
    this.transferCalculator = java.util.Objects.requireNonNull(transferCalculator);
    this.evaluator = java.util.Objects.requireNonNull(evaluator);
  }

  public FrequencyResponseResult calculate(EffectiveSealedEnclosureValues<T> values, FrequencySweep sweep) {
    return calculate(values, List.of(), sweep);
  }

  public FrequencyResponseResult calculate(EffectiveSealedEnclosureValues<T> values, List<Filter> filters, FrequencySweep sweep) {
    var transfer = transferCalculator.calculate(values, filters, sweep);
    var points = new ArrayList<FrequencyResponsePoint>(transfer.points().size());

    for (var point : transfer.points()) {
      var real = evaluator.apply(point.value().real());
      var imaginary = evaluator.apply(point.value().imaginary());
      var magnitudeSquared = evaluator.add(evaluator.square(real), evaluator.square(imaginary));
      var decibels = evaluator.multiply(evaluator.ten(), evaluator.log10(magnitudeSquared));
      points.add(new FrequencyResponsePoint(point.frequency(), new Decibel(evaluator.toValue(decibels))));
    }

    return new FrequencyResponseResult(new FrequencyResponse(points), null);
  }
}
