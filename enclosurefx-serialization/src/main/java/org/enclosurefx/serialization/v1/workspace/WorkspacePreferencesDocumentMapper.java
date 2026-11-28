package org.enclosurefx.serialization.v1.workspace;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import org.enclosurefx.workspace.graph.AxisRange;
import org.enclosurefx.workspace.graph.GraphPreferences;
import org.enclosurefx.workspace.graph.GraphType;
import org.enclosurefx.workspace.graph.GridPreferences;
import org.enclosurefx.workspace.WorkspacePreferences;
import org.enclosurefx.workspace.graph.XAxisPreferences;
import org.enclosurefx.workspace.graph.YAxisPreferences;
import org.enclosurefx.serialization.v1.workspace.WorkspacePreferencesDocument.AxisRangeDocument;

public final class WorkspacePreferencesDocumentMapper {

  public WorkspacePreferencesDocument toDocument(WorkspacePreferences preferences) {
    var graph = preferences.graphs();
    return new WorkspacePreferencesDocument(
        graph.x().individual(),
        graph.x().all().minimum(),
        graph.x().all().maximum(),
        toDocumentRanges(graph.x().perType()),
        graph.y().individual(),
        toDocumentRanges(graph.y().perType()),
        graph.grid().xMajor(), graph.grid().xMinor(),
        graph.grid().yMajor(), graph.grid().yMinor());
  }

  public WorkspacePreferences fromDocument(WorkspacePreferencesDocument document) {
    if (document == null) {
      return WorkspacePreferences.defaults();
    }
    var x = new XAxisPreferences(document.individualX(),
        new AxisRange(document.allXMin(), document.allXMax()),
        fromDocumentRanges(document.xByType()));
    var y = new YAxisPreferences(document.individualY(),
        fromDocumentRanges(document.yByType()));
    var defaults = GridPreferences.defaults();
    var grid = new GridPreferences(
        document.xMajorGrid() == null ? defaults.xMajor() : document.xMajorGrid(),
        document.xMinorGrid() == null ? defaults.xMinor() : document.xMinorGrid(),
        document.yMajorGrid() == null ? defaults.yMajor() : document.yMajorGrid(),
        document.yMinorGrid() == null ? defaults.yMinor() : document.yMinorGrid());
    return new WorkspacePreferences(new GraphPreferences(x, y, grid));
  }

  private Map<String, AxisRangeDocument> toDocumentRanges(Map<GraphType, AxisRange> values) {
    var result = new HashMap<String, AxisRangeDocument>();
    values.forEach((type, range) ->
        result.put(type.name(), new AxisRangeDocument(range.minimum(), range.maximum())));
    return result;
  }

  private Map<GraphType, AxisRange> fromDocumentRanges(Map<String, AxisRangeDocument> values) {
    var result = new EnumMap<GraphType, AxisRange>(GraphType.class);
    if (values != null) {
      values.forEach((name, range) -> {
        try {
          result.put(GraphType.valueOf(name), new AxisRange(range.minimum(), range.maximum()));
        } catch (IllegalArgumentException ignored) {
          // Ignore graph types from newer versions.
        }
      });
    }
    return result;
  }
}
