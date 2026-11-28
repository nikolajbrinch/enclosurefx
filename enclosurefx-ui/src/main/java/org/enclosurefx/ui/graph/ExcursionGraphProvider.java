package org.enclosurefx.ui.graph;

import org.enclosurefx.ui.i18n.Messages;

import java.util.List;
import java.util.Optional;

import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.CalculatedDesignResult;
import org.enclosurefx.physics.ExcursionResponse;
import org.enclosurefx.physics.ExcursionResponseMetrics;
import org.enclosurefx.physics.ExcursionResult;

public final class ExcursionGraphProvider<T> extends AbstractGraphProvider<T, Length, ExcursionResponse> {

  public ExcursionGraphProvider(ValueEvaluator<T> evaluator) {
    super(evaluator);
  }

  @Override
  public Optional<GraphData> graphData(List<CalculatedDesignResult> calculatedDesignResults) {
    if (calculatedDesignResults.isEmpty()) {
      return Optional.empty();
    }

    var series = createGraphSeries(calculatedDesignResults, d -> Optional.ofNullable(d.excursionResult()).map(ExcursionResult::response),
        Length::millimetres);

    if (series.isEmpty()) {
      return Optional.empty();
    }

    var calculatedDesign = calculatedDesignResults.size() == 1 ? calculatedDesignResults.getFirst().calculatedDesign() : null;

    List<GraphReferenceLine> referenceLines = calculatedDesign != null && calculatedDesign.xmax() != null ? List.of(
        new GraphReferenceLine("Xmax", evaluator().toDouble(calculatedDesign.xmax().millimetres()))) : List.of();

    GraphMetrics metrics = null;

    if (calculatedDesignResults.size() == 1) {
      var excursionResult =
          calculatedDesignResults.getFirst().calculatedDesign().excursionResult();

      if (excursionResult != null && excursionResult.metrics() != null) {
        metrics = toGraphMetrics(excursionResult.metrics());
      }
    }

    return Optional.of(new GraphData(series, List.of(), referenceLines, metrics));
  }

  private GraphMetrics toGraphMetrics(ExcursionResponseMetrics metrics) {
    var maximum = metrics.maximum();

    var excursion = evaluator().toDouble(maximum.value().millimetres());

    var frequency = evaluator().toDouble(maximum.frequency().hertz());

    return new GraphMetrics(Messages.get("graph_excursion_short", excursion), Messages.get("graph_excursion_long", excursion, frequency));
  }
}
