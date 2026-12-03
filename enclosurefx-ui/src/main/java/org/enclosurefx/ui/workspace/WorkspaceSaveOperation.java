package org.enclosurefx.ui.workspace;

import java.nio.file.Path;
import java.util.Objects;
import org.enclosurefx.application.workspace.WorkspaceSession;
import org.enclosurefx.serialization.v1.WorkspaceSerializer;
import org.enclosurefx.workspace.Workspace;

/** Testable persistence boundary. A failed write must never change the session savepoint. */
final class WorkspaceSaveOperation {
  private WorkspaceSaveOperation() {}

  static void save(WorkspaceSession session, Path destination,
      Workspace savedWorkspace, WorkspaceSerializer serializer) {
    Objects.requireNonNull(session);
    Objects.requireNonNull(destination);
    Objects.requireNonNull(savedWorkspace);
    Objects.requireNonNull(serializer);

    serializer.write(destination, savedWorkspace);
    session.markSaved(savedWorkspace, destination);
  }
}
