package org.enclosurefx.ui.graph;

import org.enclosurefx.ui.i18n.Messages;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.enclosurefx.domain.quantity.Power;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.CalculatedDesignResult;
import org.enclosurefx.physics.PowerResponse;
import org.enclosurefx.physics.PowerResult;

public final class PowerGraphProvider<T>
    extends AbstractGraphProvider<T, Power, PowerResponse> {

  public PowerGraphProvider(ValueEvaluator<T> evaluator) {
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
        design -> Optional.ofNullable(design.powerResult())
            .map(PowerResult::response),
        Power::watts
    );

    if (series.isEmpty()) {
      return Optional.empty();
    }

    GraphMetrics metrics = null;
    List<GraphReferenceLine> referenceLines = List.of();

    if (calculatedDesignResults.size() == 1) {
      var calculatedDesign = calculatedDesignResults
          .getFirst()
          .calculatedDesign();

      metrics = createMetrics(series.getFirst());

      var aesPower = calculatedDesign.aesPower();

      if (aesPower != null) {
        var watts = evaluator().toDouble(aesPower.watts());

        if (Double.isFinite(watts) && watts > 0) {
          referenceLines = List.of(
              new GraphReferenceLine(
                  Messages.get("graph_power_aes_reference", watts),
                  watts
              )
          );
        }
      }
    }

    return Optional.of(
        new GraphData(series, List.of(), referenceLines, metrics));
  }

  private GraphMetrics createMetrics(GraphSeries series) {
    return series.points().stream()
        .filter(point ->
            Double.isFinite(point.x())
                && Double.isFinite(point.y()))
        .max(Comparator.comparingDouble(GraphPoint::y))
        .map(maximum -> new GraphMetrics(
            Messages.get("graph_power_short", maximum.y()),
            Messages.get("graph_power_long", maximum.y(), maximum.x())
        ))
        .orElse(null);
  }
}
