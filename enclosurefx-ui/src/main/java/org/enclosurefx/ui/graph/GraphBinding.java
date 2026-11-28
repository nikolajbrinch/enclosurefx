package org.enclosurefx.ui.graph;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import org.enclosurefx.physics.CalculatedDesignResult;

public final class GraphBinding {

  private final AbstractGraph graph;
  private final Function<List<CalculatedDesignResult>, Optional<GraphData>> provider;

  public GraphBinding(
      AbstractGraph graph,
      Function<List<CalculatedDesignResult>, Optional<GraphData>> provider) {

    this.graph = Objects.requireNonNull(graph);
    this.provider = Objects.requireNonNull(provider);
  }

  public AbstractGraph graph() {
    return graph;
  }

  public Optional<GraphData> graphData(
      List<CalculatedDesignResult> calculatedDesigns) {

    return provider.apply(calculatedDesigns);
  }
}
