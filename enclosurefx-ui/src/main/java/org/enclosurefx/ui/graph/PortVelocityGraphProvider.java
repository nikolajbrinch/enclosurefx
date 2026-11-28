package org.enclosurefx.ui.graph;

import org.enclosurefx.ui.i18n.Messages;

import java.util.List;
import java.util.Optional;

import org.enclosurefx.domain.quantity.Velocity;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.CalculatedDesignResult;
import org.enclosurefx.physics.PortVelocityResponse;
import org.enclosurefx.physics.PortVelocityResponseMetrics;
import org.enclosurefx.physics.PortVelocityResult;

public final class PortVelocityGraphProvider<T> extends AbstractGraphProvider<T, Velocity, PortVelocityResponse> {

  public PortVelocityGraphProvider(ValueEvaluator<T> evaluator) {
    super(evaluator);
  }

  @Override
  public Optional<GraphData> graphData(List<CalculatedDesignResult> calculatedDesignResults) {
    if (calculatedDesignResults.isEmpty()) {
      return Optional.empty();
    }

    var series = createGraphSeries(calculatedDesignResults, d -> Optional.ofNullable(d.portVelocityResult()).map(PortVelocityResult::response),
        Velocity::metresPerSecond);

    if (series.isEmpty()) {
      return Optional.empty();
    }

    var result = calculatedDesignResults.size() == 1 ? calculatedDesignResults.getFirst().calculatedDesign().portVelocityResult()
        : null;

    var metrics = result != null ? toGraphMetrics(result.metrics()) : null;

    return Optional.of(new GraphData(series, List.of(), List.of(), metrics));
  }

  private GraphMetrics toGraphMetrics(PortVelocityResponseMetrics metrics) {
    var maximum = metrics.maximum();

    var velocity = evaluator().toDouble(maximum.value().metresPerSecond());

    var frequency = evaluator().toDouble(maximum.frequency().hertz());

    return new GraphMetrics(Messages.get("graph_port_velocity_short", velocity), Messages.get("graph_port_velocity_long", velocity, frequency));
  }
}
