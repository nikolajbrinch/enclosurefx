package org.enclosurefx.workspace.graph;

/** An axis is either automatic or has a complete explicit interval. */
public record AxisRange(Double minimum, Double maximum) {
  public AxisRange {
    if ((minimum == null) != (maximum == null)) {
      throw new IllegalArgumentException("Specify both axis bounds or neither");
    }
    if (minimum != null && !Double.isFinite(minimum)
        || maximum != null && !Double.isFinite(maximum)) {
      throw new IllegalArgumentException("Axis bounds must be finite");
    }
    if (minimum != null && maximum != null && minimum >= maximum) {
      throw new IllegalArgumentException("Minimum must be less than maximum");
    }
  }

  public static AxisRange auto() {
    return new AxisRange(null, null);
  }

  public boolean isAuto() {
    return minimum == null && maximum == null;
  }
}
