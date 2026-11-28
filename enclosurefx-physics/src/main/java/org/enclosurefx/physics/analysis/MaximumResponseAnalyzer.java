package org.enclosurefx.physics.analysis;

import java.util.List;
import java.util.function.Function;

import org.enclosurefx.math.Value;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.ResponseMaximum;
import org.enclosurefx.physics.ResponsePoint;

public final class MaximumResponseAnalyzer<T, V> {

  private final ValueEvaluator<T> evaluator;
  private final Function<V, Value> valueExtractor;

  public MaximumResponseAnalyzer(ValueEvaluator<T> evaluator, Function<V, Value> valueExtractor) {
    this.evaluator = evaluator;
    this.valueExtractor = valueExtractor;
  }

  public ResponseMaximum<V> analyze(List<? extends ResponsePoint<V>> points) {
    if (points.isEmpty()) {
      throw new IllegalArgumentException("Cannot analyze an empty response");
    }

    var maximum = points.getFirst();

    for (var point : points) {
      var value = evaluator.apply(valueExtractor.apply(point.value()));

      var maximumValue = evaluator.apply(valueExtractor.apply(maximum.value()));

      if (evaluator.compare(value, maximumValue) > 0) {
        maximum = point;
      }
    }

    return new ResponseMaximum<>(maximum.frequency(), maximum.value());
  }
}
