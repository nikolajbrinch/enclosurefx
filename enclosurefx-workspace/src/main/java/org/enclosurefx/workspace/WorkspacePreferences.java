package org.enclosurefx.workspace;

import java.util.Objects;
import org.enclosurefx.workspace.graph.GraphPreferences;

public record WorkspacePreferences(GraphPreferences graphs) {
  public WorkspacePreferences {
    graphs = Objects.requireNonNullElseGet(graphs, GraphPreferences::defaults);
  }

  public static WorkspacePreferences defaults() {
    return new WorkspacePreferences(GraphPreferences.defaults());
  }

  public WorkspacePreferences withGraphs(GraphPreferences value) {
    return new WorkspacePreferences(value);
  }
}
