package org.enclosurefx.ui.graph;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.CalculatedDesign;
import org.enclosurefx.physics.CalculatedDesignResult;
import org.enclosurefx.physics.Response;
import org.enclosurefx.physics.ResponsePoint;

public abstract class AbstractGraphProvider<T, V, R extends Response<V, ? extends ResponsePoint<V>>> implements GraphProvider<V, R> {

  private final ValueEvaluator<T> evaluator;

  protected AbstractGraphProvider(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
  }

  protected ValueEvaluator<T> evaluator() {
    return evaluator;
  }

  protected List<GraphSeries> createGraphSeries(List<CalculatedDesignResult> calculatedDesignResults,
      Function<CalculatedDesign, Optional<R>> responseExtractor, Function<V, Value> mapper) {
    return calculatedDesignResults.stream().flatMap(
        result -> responseExtractor.apply(result.calculatedDesign())
            .map(response -> toGraphSeries(response, result.designId(), result.name(), mapper))
            .stream()).toList();
  }

  protected GraphSeries toGraphSeries(R response, org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId designId,
      String name, Function<V, Value> mapper) {
    return new GraphSeries(designId, name, response.points().stream()
        .map(point -> new GraphPoint(evaluator.toDouble(point.frequency().hertz()),
            evaluator.toDouble(mapper.apply(point.value())))).toList());
  }

}
