package org.enclosurefx.physics.analysis;

import java.util.List;
import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.ResponsePoint;

public final class DecibelResponseAnalyzer<T> {

  private final ValueEvaluator<T> evaluator;

  public DecibelResponseAnalyzer(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
  }

  public Frequency lowerFrequencyCrossing(List<? extends ResponsePoint<Decibel>> points, Decibel level) {
    return lowerFrequencyCrossing(points, evaluator.apply(level.decibels()));
  }

  private Frequency lowerFrequencyCrossing(List<? extends ResponsePoint<Decibel>> points, T targetDb) {
    for (int i = 1; i < points.size(); i++) {
      var previous = points.get(i - 1);
      var current = points.get(i);

      var previousDb = evaluator.apply(previous.value().decibels());

      var currentDb = evaluator.apply(current.value().decibels());

      if (evaluator.compare(previousDb, targetDb) == 0) {
        return previous.frequency();
      }

      if (evaluator.compare(currentDb, targetDb) == 0) {
        return current.frequency();
      }

      if (!crosses(previousDb, currentDb, targetDb)) {
        continue;
      }

      var previousFrequency = evaluator.apply(previous.frequency().hertz());

      var currentFrequency = evaluator.apply(current.frequency().hertz());

      var crossing = interpolateLogFrequency(previousFrequency, previousDb, currentFrequency, currentDb, targetDb);

      return Frequency.hertz(evaluator.toValue(crossing));
    }

    return null;
  }

  private boolean crosses(T first, T second, T target) {
    var firstComparison = evaluator.compare(first, target);
    var secondComparison = evaluator.compare(second, target);

    return (firstComparison < 0 && secondComparison > 0) || (firstComparison > 0 && secondComparison < 0);
  }

  private T interpolateLogFrequency(T firstFrequency, T firstDb, T secondFrequency, T secondDb, T targetDb) {
    if (evaluator.compare(firstDb, secondDb) == 0) {
      return firstFrequency;
    }

    var fraction = evaluator.divide(evaluator.subtract(targetDb, firstDb), evaluator.subtract(secondDb, firstDb));

    var firstLog = evaluator.log10(firstFrequency);
    var secondLog = evaluator.log10(secondFrequency);

    var interpolatedLog = evaluator.add(firstLog, evaluator.multiply(fraction, evaluator.subtract(secondLog, firstLog)));

    return evaluator.pow(evaluator.ten(), interpolatedLog);
  }
}
