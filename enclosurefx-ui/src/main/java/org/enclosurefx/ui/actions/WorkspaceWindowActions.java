package org.enclosurefx.ui.actions;

import java.nio.file.Path;
import java.util.Objects;
import org.enclosurefx.application.workspace.WorkspaceSession;
import org.enclosurefx.ui.workspace.WorkspaceWindowManager;

public final class WorkspaceWindowActions implements WorkspaceActions {

  private final WorkspaceSession session;
  private final WorkspaceWindowManager windowManager;
  private final Runnable commitPendingEdits;

  public WorkspaceWindowActions(WorkspaceSession session, WorkspaceWindowManager windowManager, Runnable commitPendingEdits) {
    this.session = Objects.requireNonNull(session);
    this.windowManager = Objects.requireNonNull(windowManager);
    this.commitPendingEdits =
        Objects.requireNonNull(commitPendingEdits);
  }

  @Override
  public void newWorkspace() {
    windowManager.newWorkspace();
  }

  @Override
  public void openWorkspace() {
    commitPendingEdits.run();
    windowManager.openWorkspace(session);
  }

  @Override
  public void openWorkspace(Path path) {
    commitPendingEdits.run();
    windowManager.openWorkspace(session, path);
  }

  @Override
  public void saveWorkspace() {
    commitPendingEdits.run();
    windowManager.saveWorkspace(session);
  }

  @Override
  public void saveWorkspaceAs() {
    commitPendingEdits.run();
    windowManager.saveWorkspaceAs(session);
  }

  @Override
  public void closeWorkspace() {
    commitPendingEdits.run();
    windowManager.closeWorkspace(session);
  }
}
