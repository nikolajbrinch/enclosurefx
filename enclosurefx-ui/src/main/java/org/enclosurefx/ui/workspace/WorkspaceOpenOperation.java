package org.enclosurefx.ui.workspace;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import org.enclosurefx.platform.filesystem.FileConflictException;
import org.enclosurefx.platform.filesystem.FileVersion;
import org.enclosurefx.serialization.v1.WorkspaceSerializer;
import org.enclosurefx.workspace.Workspace;

/** Testable read boundary: do not expose a workspace until its disk version is stable. */
final class WorkspaceOpenOperation {
  private WorkspaceOpenOperation() {}

  record OpenedWorkspace(Workspace workspace, FileVersion version) {}

  static OpenedWorkspace readAtVersion(Path path, WorkspaceSerializer serializer) throws IOException {
    Objects.requireNonNull(path);
    Objects.requireNonNull(serializer);
    var before = FileVersion.capture(path);
    if (!before.exists()) {
      throw new FileConflictException(path, "The selected workspace no longer exists");
    }
    var workspace = serializer.read(path);
    before.verifyUnchanged(path);
    return new OpenedWorkspace(workspace, before);
  }
}
