package org.enclosurefx.serialization.v1;

import java.nio.file.Path;
import org.enclosurefx.workspace.Workspace;

public interface WorkspaceSerializer {

  void write(Path path, Workspace workspace) throws WorkspaceSerializationException;

  Workspace read(Path path);
}
