package org.enclosurefx.ui.graph;

import org.enclosurefx.ui.i18n.Messages;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.CalculatedDesignResult;
import org.enclosurefx.physics.FrequencyResponse;
import org.enclosurefx.physics.FrequencyResponseMetrics;
import org.enclosurefx.physics.FrequencyResponseResult;

public final class ResponseGraphProvider<T> extends AbstractGraphProvider<T, Decibel, FrequencyResponse> {

  public ResponseGraphProvider(ValueEvaluator<T> evaluator) {
    super(evaluator);
  }

  @Override
  public Optional<GraphData> graphData(List<CalculatedDesignResult> calculatedDesignResults) {
    if (calculatedDesignResults.isEmpty()) {
      return Optional.empty();
    }

    var series = createGraphSeries(calculatedDesignResults, d -> Optional.ofNullable(d.frequencyResponseResult()).map(FrequencyResponseResult::response),
        Decibel::decibels);

    if (series.isEmpty()) {
      return Optional.empty();
    }

    var result = calculatedDesignResults.size() == 1 ? calculatedDesignResults.getFirst().calculatedDesign().frequencyResponseResult() : null;

    var markers = result == null || result.metrics() == null
        ? List.<GraphMarker>of() : toMarkers(result.metrics());

    var metrics = result == null || result.metrics() == null
        ? null : toGraphMetrics(result.metrics());

    return Optional.of(new GraphData(series, markers, List.of(), metrics));
  }

  private List<GraphMarker> toMarkers(FrequencyResponseMetrics metrics) {
    return Stream.of(
            marker("f3", metrics.f3(), -3.0),
            marker("f6", metrics.f6(), -6.0),
            marker("f10", metrics.f10(), -10.0))
        .filter(Objects::nonNull)
        .toList();
  }

  private GraphMarker marker(String label, Frequency frequency, double level) {
    return frequency != null
        ? new GraphMarker(label, evaluator().toDouble(frequency.hertz()), level)
        : null;
  }

  private GraphMetrics toGraphMetrics(FrequencyResponseMetrics metrics) {
    var shortValues = Stream.of(
            metrics.f3() != null ? shortFrequency("F3", metrics.f3()) : null,
            metrics.f6() != null ? shortFrequency("F6", metrics.f6()) : null,
            metrics.f10() != null ? shortFrequency("F10", metrics.f10()) : null)
        .filter(Objects::nonNull)
        .toList();

    var longValues = Stream.of(
            metrics.f3() != null ? longFrequency("F3", metrics.f3()) : null,
            metrics.f6() != null ? longFrequency("F6", metrics.f6()) : null,
            metrics.f10() != null ? longFrequency("F10", metrics.f10()) : null)
        .filter(Objects::nonNull)
        .toList();

    if (shortValues.isEmpty()) {
      return null;
    }

    return new GraphMetrics(
        String.join("  ·  ", shortValues),
        String.join("  ·  ", longValues));
  }

  private String shortFrequency(String label, Frequency frequency) {
    return Messages.get("graph_response_frequency_short", label, evaluator().toDouble(frequency.hertz()));
  }

  private String longFrequency(String label, Frequency frequency) {
    return Messages.get("graph_response_frequency_long", label, evaluator().toDouble(frequency.hertz()));
  }
}
