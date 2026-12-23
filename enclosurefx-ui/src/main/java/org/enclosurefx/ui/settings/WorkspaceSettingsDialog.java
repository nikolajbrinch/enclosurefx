package org.enclosurefx.ui.settings;

import org.enclosurefx.ui.i18n.Messages;

import java.io.IOException;
import java.util.function.Consumer;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import org.enclosurefx.ui.window.DialogWindowManager;
import org.enclosurefx.workspace.graph.GraphPreferences;

public final class WorkspaceSettingsDialog {
  private WorkspaceSettingsDialog() {}

  public static void show(Stage owner, DialogWindowManager dialogs,
      GraphPreferences preferences, Consumer<GraphPreferences> onApply) {
    try {
      var loader = new FXMLLoader(WorkspaceSettingsDialog.class.getResource(
          "/org/enclosurefx/ui/settings/Settings.fxml"), Messages.bundle());
      var controller = new WorkspaceSettingsController();
      loader.setController(controller);
      var root = (javafx.scene.Parent) loader.load();
      dialogs.show(owner, root, Messages.get("settings_workspace_title"),
          stage -> {
            stage.setResizable(false);
            controller.configure(stage, preferences, onApply);
          });
    } catch (IOException exception) {
      throw new IllegalStateException("Could not open workspace preferences", exception);
    }
  }
}
