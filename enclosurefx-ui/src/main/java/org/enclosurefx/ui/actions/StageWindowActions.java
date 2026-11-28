package org.enclosurefx.ui.actions;

import java.util.Objects;
import javafx.stage.Stage;
import org.enclosurefx.ui.workspace.WorkspaceWindowManager;

public final class StageWindowActions implements WindowActions {

  private final Stage stage;
  private final WorkspaceWindowManager windowManager;

  public StageWindowActions(Stage stage, WorkspaceWindowManager windowManager) {
    this.stage = Objects.requireNonNull(stage);
    this.windowManager = Objects.requireNonNull(windowManager);
  }

  @Override
  public void minimize() {
    stage.setIconified(true);
  }

  @Override
  public void zoom() {
    stage.setMaximized(!stage.isMaximized());
  }

  @Override
  public void toggleFullScreen() {
    stage.setFullScreen(!stage.isFullScreen());
  }

  @Override
  public void center() {
    stage.centerOnScreen();
  }

  @Override
  public void bringAllToFront() {
    windowManager.bringAllToFront();
  }
}
