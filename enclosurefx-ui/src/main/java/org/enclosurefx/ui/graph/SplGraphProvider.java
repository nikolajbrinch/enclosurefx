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
import org.enclosurefx.physics.SplResponse;
import org.enclosurefx.physics.SplResponseMetrics;
import org.enclosurefx.physics.SplResult;

public final class SplGraphProvider<T> extends AbstractGraphProvider<T, Decibel, SplResponse> {

  public SplGraphProvider(ValueEvaluator<T> evaluator) {
    super(evaluator);
  }

  @Override
  public Optional<GraphData> graphData(List<CalculatedDesignResult> calculatedDesignResults) {
    if (calculatedDesignResults.isEmpty()) {
      return Optional.empty();
    }

    var series = createGraphSeries(calculatedDesignResults, d -> Optional.ofNullable(d.splResult()).map(SplResult::response), Decibel::decibels);

    if (series.isEmpty()) {
      return Optional.empty();
    }

    var result = calculatedDesignResults.size() == 1 ? calculatedDesignResults.getFirst().calculatedDesign().splResult()
        : null;

    var markers = result != null && result.metrics() != null
        ? toMarkers(result) : List.<GraphMarker>of();

    var metrics = result != null && result.metrics() != null
        ? toGraphMetrics(result.metrics()) : null;

    return Optional.of(new GraphData(series, markers, List.of(), metrics));
  }

  private List<GraphMarker> toMarkers(SplResult result) {
    var metrics = result.metrics();
    var response = result.response();

    return Stream.of(
            metrics.f3() != null ? marker("f3", metrics.f3(), response) : null,
            metrics.f6() != null ? marker("f6", metrics.f6(), response) : null,
            metrics.f10() != null ? marker("f10", metrics.f10(), response) : null)
        .filter(Objects::nonNull)
        .toList();
  }

  private GraphMarker marker(String label, Frequency frequency, SplResponse response) {
    var x = evaluator().toDouble(frequency.hertz());
    var y = valueAt(response, x);

    return new GraphMarker(label, x, y);
  }

  private double valueAt(SplResponse response, double frequencyHz) {
    var points = response.points();

    for (var i = 1; i < points.size(); i++) {
      var previous = points.get(i - 1);
      var current = points.get(i);

      var f1 = evaluator().toDouble(previous.frequency().hertz());

      var f2 = evaluator().toDouble(current.frequency().hertz());

      if (frequencyHz < f1 || frequencyHz > f2) {
        continue;
      }

      var y1 = evaluator().toDouble(previous.value().decibels());

      var y2 = evaluator().toDouble(current.value().decibels());

      if (f1 == f2) {
        return y1;
      }

      var fraction = (Math.log(frequencyHz) - Math.log(f1)) / (Math.log(f2) - Math.log(f1));

      return y1 + fraction * (y2 - y1);
    }

    throw new IllegalArgumentException("Frequency outside SPL response: " + frequencyHz);
  }

  private GraphMetrics toGraphMetrics(SplResponseMetrics metrics) {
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

    var maximumDb = evaluator().toDouble(metrics.maximum().value().decibels());
    var maximumHz = evaluator().toDouble(metrics.maximum().frequency().hertz());

    var shortText = String.join("  ·  ", shortValues);
    var longText = String.join("  ·  ", longValues);

    if (!shortText.isEmpty()) {
      shortText += "  ·  ";
    }

    if (!longText.isEmpty()) {
      longText += "  ·  ";
    }

    return new GraphMetrics(
        shortText + Messages.get("graph_spl_max_short", maximumDb),
        longText + Messages.get("graph_spl_max_long", maximumDb, maximumHz));
  }

  private String shortFrequency(String label, Frequency frequency) {
    return Messages.get("graph_spl_frequency_short", label, evaluator().toDouble(frequency.hertz()));
  }

  private String longFrequency(String label, Frequency frequency) {
    return Messages.get("graph_spl_frequency_long", label, evaluator().toDouble(frequency.hertz()));
  }
}
