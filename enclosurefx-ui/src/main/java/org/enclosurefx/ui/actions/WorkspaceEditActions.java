package org.enclosurefx.ui.actions;

import java.util.Objects;
import org.enclosurefx.application.workspace.WorkspaceSession;

/** Bridges editor actions to the workspace history and its view projection. */
public final class WorkspaceEditActions implements EditActions {
  private final WorkspaceSession session;
  private final Runnable refreshView;

  public WorkspaceEditActions(WorkspaceSession session, Runnable refreshView) {
    this.session = Objects.requireNonNull(session);
    this.refreshView = Objects.requireNonNull(refreshView);
  }

  @Override
  public void undo() {
    if (session.undo()) {
      refreshView.run();
    }
  }

  @Override
  public void redo() {
    if (session.redo()) {
      refreshView.run();
    }
  }
}
