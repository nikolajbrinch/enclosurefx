package org.enclosurefx.ui.graph;

import java.util.Objects;
import org.enclosurefx.workspace.graph.GraphType;

public final class GraphSlot {

  private final GraphPane pane;

  private GraphType type;
  private GraphBinding binding;

  public GraphSlot(GraphPane pane) {
    this.pane = Objects.requireNonNull(pane);
  }

  public GraphPane pane() {
    return pane;
  }

  public GraphType type() {
    return type;
  }

  public GraphBinding binding() {
    return binding;
  }

  public void setBinding(
      GraphType type,
      GraphBinding binding) {

    this.type = Objects.requireNonNull(type);
    this.binding = Objects.requireNonNull(binding);

    pane.setGraph(type, binding.graph());
  }
}
