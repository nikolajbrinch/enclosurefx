package org.enclosurefx.workspace.graph;

import java.util.Map;
import java.util.Objects;

public record XAxisPreferences(boolean individual, AxisRange all, Map<GraphType, AxisRange> perType) {

  public XAxisPreferences {
    all = Objects.requireNonNullElseGet(all, AxisRange::auto);
    perType = perType == null ? Map.of() : Map.copyOf(perType);
    validate(all);
    perType.values().forEach(XAxisPreferences::validate);
  }

  private static void validate(AxisRange range) {
    if (range.minimum() != null && range.minimum() <= 0
        || range.maximum() != null && range.maximum() <= 0) {
      throw new IllegalArgumentException("Logarithmic frequency bounds must be positive");
    }
  }

  public static XAxisPreferences defaults() {
    return new XAxisPreferences(false, new AxisRange(5.0, 25_000.0), Map.of());
  }

  public AxisRange forType(GraphType type) {
    return individual ? perType.getOrDefault(type, AxisRange.auto()) : all;
  }

  public XAxisPreferences withAll(AxisRange range) {
    return new XAxisPreferences(individual, range, perType);
  }

  public XAxisPreferences withIndividual(boolean value) {
    return new XAxisPreferences(value, all, perType);
  }

  public XAxisPreferences withType(GraphType type, AxisRange range) {
    var updated = new java.util.EnumMap<GraphType, AxisRange>(GraphType.class);
    updated.putAll(perType);
    updated.put(type, range);
    return new XAxisPreferences(individual, all, updated);
  }
}
