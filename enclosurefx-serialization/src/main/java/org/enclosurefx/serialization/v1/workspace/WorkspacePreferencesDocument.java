package org.enclosurefx.serialization.v1.workspace;

import java.util.Map;

public record WorkspacePreferencesDocument(
    boolean individualX,
    Double allXMin,
    Double allXMax,
    Map<String, AxisRangeDocument> xByType,
    boolean individualY,
    Map<String, AxisRangeDocument> yByType,
    Boolean xMajorGrid, Boolean xMinorGrid, Boolean yMajorGrid, Boolean yMinorGrid) {

  public record AxisRangeDocument(Double minimum, Double maximum) {
  }
}
