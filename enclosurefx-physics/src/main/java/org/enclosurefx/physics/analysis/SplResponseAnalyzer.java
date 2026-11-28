package org.enclosurefx.physics.analysis;

import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencyResponseMetrics;
import org.enclosurefx.physics.SplResponse;
import org.enclosurefx.physics.SplResponseMetrics;

public final class SplResponseAnalyzer<T> {

  private final MaximumResponseAnalyzer<T, Decibel> maximumResponseAnalyzer;

  public SplResponseAnalyzer(ValueEvaluator<T> evaluator) {
    this.maximumResponseAnalyzer =
        new MaximumResponseAnalyzer<>(
            evaluator,
            Decibel::decibels);
  }

  public SplResponseMetrics analyze(
      SplResponse response,
      FrequencyResponseMetrics frequencyResponseMetrics
  ) {
    return new SplResponseMetrics(
        frequencyResponseMetrics.f3(),
        frequencyResponseMetrics.f6(),
        frequencyResponseMetrics.f10(),
        maximumResponseAnalyzer.analyze(response.points()));
  }
}
