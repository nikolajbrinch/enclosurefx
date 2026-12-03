package org.enclosurefx.ui.workspace;

import java.nio.file.Path;
import java.util.Optional;
import javafx.stage.Window;

public interface WorkspaceFileDialogs {

  Optional<Path> saveWorkspace(Window owner);

  Optional<Path> openWorkspace(Window owner);

  void showWorkspaceAlreadyOpen(Window owner, String workspaceName);

  void showWorkspaceNotFound(Window owner, Path path);

  void showWorkspaceSaveError(Window owner, Path path, Throwable cause);

  /** Authorization for overwriting the destination as currently observed. */
  boolean confirmWorkspaceOverwrite(Window owner, Path destination);

  void showWorkspaceSaveConflict(Window owner, Path destination);

  SaveChangesResult confirmSaveChanges(
      Window owner,
      String workspaceName
  );
}
