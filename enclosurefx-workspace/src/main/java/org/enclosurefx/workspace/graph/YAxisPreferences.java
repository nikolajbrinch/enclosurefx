package org.enclosurefx.workspace.graph;

import java.util.Map;

/** A shared numeric Y range is invalid because graph types have different units. */
public record YAxisPreferences(boolean individual, Map<GraphType, AxisRange> perType) {

  public YAxisPreferences {
    perType = perType == null ? Map.of() : Map.copyOf(perType);
  }

  public static YAxisPreferences defaults() {
    return new YAxisPreferences(false, Map.of());
  }

  public AxisRange forType(GraphType type) {
    return individual ? perType.getOrDefault(type, AxisRange.auto()) : AxisRange.auto();
  }

  public YAxisPreferences withIndividual(boolean value) {
    return new YAxisPreferences(value, perType);
  }

  public YAxisPreferences withType(GraphType type, AxisRange range) {
    var updated = new java.util.EnumMap<GraphType, AxisRange>(GraphType.class);
    updated.putAll(perType);
    updated.put(type, range);
    return new YAxisPreferences(individual, updated);
  }
}
