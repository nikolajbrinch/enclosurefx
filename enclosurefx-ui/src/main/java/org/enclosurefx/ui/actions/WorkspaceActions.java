package org.enclosurefx.ui.actions;

import java.nio.file.Path;

public interface WorkspaceActions {

  void newWorkspace();

  void openWorkspace();

  void openWorkspace(Path path);

  void saveWorkspace();

  void saveWorkspaceAs();

  void closeWorkspace();
}
