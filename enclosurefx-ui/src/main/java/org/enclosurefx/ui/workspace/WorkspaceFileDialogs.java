package org.enclosurefx.ui.workspace;

import java.nio.file.Path;
import java.util.Optional;
import javafx.stage.Window;

public interface WorkspaceFileDialogs {

  Optional<Path> saveWorkspace(Window owner);

  Optional<Path> openWorkspace(Window owner);

  void showWorkspaceAlreadyOpen(Window owner, String workspaceName);

  SaveChangesResult confirmSaveChanges(
      Window owner,
      String workspaceName
  );
}
