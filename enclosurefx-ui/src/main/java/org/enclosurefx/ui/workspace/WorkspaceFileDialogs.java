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

  /** Report a workspace read failure without changing the open workspace. */
  void showWorkspaceOpenError(Window owner, Path path, Throwable cause);

  /** The native Save As chooser already confirms replacement; do not prompt twice. */
  SaveConflictChoice confirmWorkspaceSaveConflict(Window owner, Path destination);

  SaveChangesResult confirmSaveChanges(
      Window owner,
      String workspaceName
  );
}
