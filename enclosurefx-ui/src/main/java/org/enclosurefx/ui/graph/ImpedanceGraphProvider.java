package org.enclosurefx.ui.graph;

import org.enclosurefx.ui.i18n.Messages;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.CalculatedDesignResult;
import org.enclosurefx.physics.ImpedanceResponse;
import org.enclosurefx.physics.ImpedanceResult;

public final class ImpedanceGraphProvider<T>
    extends AbstractGraphProvider<T, Resistance, ImpedanceResponse> {

  public ImpedanceGraphProvider(ValueEvaluator<T> evaluator) {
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
        design -> Optional.ofNullable(design.impedanceResult())
            .map(ImpedanceResult::response),
        Resistance::ohms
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
        .min(Comparator.comparingDouble(GraphPoint::y))
        .map(minimum -> new GraphMetrics(
            Messages.get("graph_impedance_short", minimum.y()),
            Messages.get("graph_impedance_long", minimum.y(), minimum.x())
        ))
        .orElse(null);
  }
}
