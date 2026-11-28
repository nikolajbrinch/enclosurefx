package org.enclosurefx.physics.analysis;

import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencyResponse;
import org.enclosurefx.physics.FrequencyResponseMetrics;

public final class FrequencyResponseAnalyzer<T> {

  private final DecibelResponseAnalyzer<T> analyzer;

  public FrequencyResponseAnalyzer(ValueEvaluator<T> evaluator) {
    this.analyzer = new DecibelResponseAnalyzer<>(evaluator);
  }

  public FrequencyResponseMetrics analyze(FrequencyResponse response) {
    return new FrequencyResponseMetrics(analyzer.lowerFrequencyCrossing(response.points(), Decibel.decibels("-3")),
        analyzer.lowerFrequencyCrossing(response.points(), Decibel.decibels("-6")),
        analyzer.lowerFrequencyCrossing(response.points(), Decibel.decibels("-10")));
  }
}
