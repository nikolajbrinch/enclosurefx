package org.enclosurefx.ui.graph;

import org.enclosurefx.ui.i18n.Messages;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.enclosurefx.domain.quantity.Current;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.CalculatedDesignResult;
import org.enclosurefx.physics.CurrentResponse;
import org.enclosurefx.physics.CurrentResult;

public final class CurrentGraphProvider<T>
    extends AbstractGraphProvider<T, Current, CurrentResponse> {

  public CurrentGraphProvider(ValueEvaluator<T> evaluator) {
    super(evaluator);
  }

  @Override
  public Optional<GraphData> graphData(
      List<CalculatedDesignResult> calculatedDesignResults) {

    if (calculatedDesignResults.isEmpty()) {
      return Optional.empty();
    }

    var series = createGraphSeries(
        calculatedDesignResults,
        design -> Optional.ofNullable(design.currentResult())
            .map(CurrentResult::response),
        Current::amperes
    );

    if (series.isEmpty()) {
      return Optional.empty();
    }

    var metrics = series.size() == 1
        ? createMetrics(series.getFirst())
        : null;

    return Optional.of(
        new GraphData(series, List.of(), List.of(), metrics));
  }

  private GraphMetrics createMetrics(GraphSeries series) {
    return series.points().stream()
        .filter(point ->
            Double.isFinite(point.x()) &&
                Double.isFinite(point.y()))
        .max(Comparator.comparingDouble(GraphPoint::y))
        .map(maximum -> new GraphMetrics(
            Messages.get("graph_current_short", maximum.y()),
            Messages.get("graph_current_long", maximum.y(), maximum.x())
        ))
        .orElse(null);
  }
}
