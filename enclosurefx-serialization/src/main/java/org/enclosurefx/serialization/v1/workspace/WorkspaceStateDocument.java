package org.enclosurefx.serialization.v1.workspace;

import java.util.List;
import java.util.Map;

public record WorkspaceStateDocument(
    WindowBoundsDocument windowBounds,
    List<String> graphTypes,
    String activeDesignId,
    List<String> checkedDesignIds,
    Map<String, Object> designColours,
    Map<String, Object> designLineStyles,
    String graphMatrix
) {
  /** Old v1 workspace documents have no graph matrix field. */
  public WorkspaceStateDocument(WindowBoundsDocument windowBounds, List<String> graphTypes,
      String activeDesignId, List<String> checkedDesignIds,
      Map<String, Object> designColours, Map<String, Object> designLineStyles) {
    this(windowBounds, graphTypes, activeDesignId, checkedDesignIds,
        designColours, designLineStyles, null);
  }
}
