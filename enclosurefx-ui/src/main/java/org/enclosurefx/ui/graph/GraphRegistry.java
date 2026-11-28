package org.enclosurefx.ui.graph;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import org.enclosurefx.workspace.graph.GraphType;

public final class GraphRegistry {

  private final Map<GraphType, Supplier<GraphBinding>> bindings =
      new EnumMap<>(GraphType.class);

  public void register(
      GraphType type,
      Supplier<GraphBinding> factory) {

    Objects.requireNonNull(type);
    Objects.requireNonNull(factory);

    if (bindings.putIfAbsent(type, factory) != null) {
      throw new IllegalArgumentException(
          "Graph type already registered: " + type);
    }
  }

  public GraphBinding create(GraphType type) {
    var factory = bindings.get(type);

    if (factory == null) {
      throw new IllegalArgumentException(
          "Graph type not registered: " + type);
    }

    return factory.get();
  }

  public Set<GraphType> types() {
    return Set.copyOf(bindings.keySet());
  }
}
