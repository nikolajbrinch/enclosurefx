package org.enclosurefx.workspace.graph;

import java.util.Objects;

public record GraphPreferences(XAxisPreferences x, YAxisPreferences y, GridPreferences grid) {
  public GraphPreferences {
    x = Objects.requireNonNullElseGet(x, XAxisPreferences::defaults);
    y = Objects.requireNonNullElseGet(y, YAxisPreferences::defaults);
    grid = Objects.requireNonNullElseGet(grid, GridPreferences::defaults);
  }

  public GraphPreferences(XAxisPreferences x, YAxisPreferences y) {
    this(x, y, GridPreferences.defaults());
  }

  public static GraphPreferences defaults() {
    return new GraphPreferences(XAxisPreferences.defaults(), YAxisPreferences.defaults(), GridPreferences.defaults());
  }

  public GraphPreferences withX(XAxisPreferences value) {
    return new GraphPreferences(value, y, grid);
  }

  public GraphPreferences withY(YAxisPreferences value) {
    return new GraphPreferences(x, value, grid);
  }

  public GraphPreferences withGrid(GridPreferences value) {
    return new GraphPreferences(x, y, value);
  }

  public GraphPreferences resetAuto(GraphType type) {
    var updatedX = x.individual() ? x.withType(type, AxisRange.auto()) : x.withAll(AxisRange.auto());
    var updatedY = y.individual() ? y.withType(type, AxisRange.auto()) : y;
    return new GraphPreferences(updatedX, updatedY, grid);
  }
}
