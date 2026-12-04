package org.enclosurefx.serialization.v1;

import java.nio.file.Path;
import org.enclosurefx.platform.filesystem.FileVersion;
import org.enclosurefx.workspace.Workspace;

public interface WorkspaceSerializer {

  /**
   * Legacy unconditional persistence API, retained for non-UI callers.
   * The workspace UI must use writeIfUnchanged to avoid silent lost updates.
   */
  void write(Path path, Workspace workspace) throws WorkspaceSerializationException;

  /**
   * Opt-in conflict-aware saving. Implementations without a conditional write
   * must reject it rather than silently fall back to an unconditional overwrite.
   */
  default void writeIfUnchanged(Path path, Workspace workspace, FileVersion expected) {
    throw new UnsupportedOperationException("Conditional workspace saves are not supported");
  }

  Workspace read(Path path);
}
