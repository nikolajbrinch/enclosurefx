package org.enclosurefx.application.workspace;

import java.util.Objects;
import org.enclosurefx.workspace.Workspace;

/** Immutable snapshot of the workspace for history navigation. */
public record WorkspaceRevision(Workspace workspace, String actionKey, String commandType) {
  public WorkspaceRevision {
    Objects.requireNonNull(workspace);
    // Workspace still exposes legacy mutable methods; never retain their instance in history.
    workspace = new Workspace(workspace.id(), workspace.name(), workspace.preferences(),
        workspace.state(), workspace.designs());
    Objects.requireNonNull(actionKey);
    Objects.requireNonNull(commandType);
  }
}
