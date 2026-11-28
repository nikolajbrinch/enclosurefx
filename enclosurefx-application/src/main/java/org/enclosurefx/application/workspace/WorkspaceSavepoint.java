package org.enclosurefx.application.workspace;

import java.util.List;
import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.workspace.Workspace;
import org.enclosurefx.workspace.WorkspaceId;
import org.enclosurefx.workspace.WorkspacePreferences;
import org.enclosurefx.workspace.WorkspaceState;

/**
 * Immutable, value-based snapshot of workspace contents at the last successful save.
 * Deliberately independent of the versioned serialization implementation and history cursor.
 */
record WorkspaceSavepoint(
    WorkspaceId id,
    String name,
    WorkspacePreferences preferences,
    WorkspaceState state,
    List<LoudspeakerDesign> designs) {

  WorkspaceSavepoint {
    Objects.requireNonNull(id);
    Objects.requireNonNull(name);
    Objects.requireNonNull(preferences);
    Objects.requireNonNull(state);
    designs = List.copyOf(Objects.requireNonNull(designs));
  }

  static WorkspaceSavepoint from(Workspace workspace) {
    Objects.requireNonNull(workspace);
    // Window geometry and graph matrix are persisted presentation state.
    // Changes to them must not mark the document as edited.
    var contentState = workspace.state()
        .withWindowBounds(null)
        .withGraphMatrix(org.enclosurefx.workspace.graph.GraphMatrix.THREE_BY_TWO);
    return new WorkspaceSavepoint(workspace.id(), workspace.name(),
        workspace.preferences(), contentState, workspace.designs());
  }
}
