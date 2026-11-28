package org.enclosurefx.ui.graph;

import org.enclosurefx.ui.i18n.Messages;

import java.util.List;
import java.util.Optional;
import org.enclosurefx.domain.quantity.Time;
import org.enclosurefx.math.Values;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.CalculatedDesignResult;
import org.enclosurefx.physics.GroupDelayResponse;
import org.enclosurefx.physics.GroupDelayResponseMetrics;
import org.enclosurefx.physics.GroupDelayResult;

public final class GroupDelayGraphProvider<T> extends AbstractGraphProvider<T, Time, GroupDelayResponse> {

  public GroupDelayGraphProvider(ValueEvaluator<T> evaluator) {
    super(evaluator);
  }

  @Override
  public Optional<GraphData> graphData(List<CalculatedDesignResult> calculatedDesignResults) {
    if (calculatedDesignResults.isEmpty()) {
      return Optional.empty();
    }

    var series = createGraphSeries(calculatedDesignResults, d -> Optional.ofNullable(d.groupDelayResult()).map(GroupDelayResult::response),
        time -> time.seconds().multiply(Values.decimal("1000")));

    if (series.isEmpty()) {
      return Optional.empty();
    }

    var result = calculatedDesignResults.size() == 1 ? calculatedDesignResults.getFirst().calculatedDesign().groupDelayResult()
        : null;

    var metrics = result != null && result.metrics() != null
        ? toGraphMetrics(result.metrics()) : null;

    return Optional.of(new GraphData(series, List.of(), List.of(), metrics));
  }

  private GraphMetrics toGraphMetrics(GroupDelayResponseMetrics metrics) {
    var maximum = metrics.maximum();

    var seconds = evaluator().toDouble(maximum.value().seconds());

    var milliseconds = seconds * 1000.0;

    var frequency = evaluator().toDouble(maximum.frequency().hertz());

    return new GraphMetrics(Messages.get("graph_group_delay_short", milliseconds), Messages.get("graph_group_delay_long", milliseconds, frequency));
  }
}
