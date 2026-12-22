package org.enclosurefx.ui.settings;

import java.io.IOException;
import org.enclosurefx.ui.fxml.FxmlViews;
import javafx.stage.Window;
import org.enclosurefx.application.settings.ApplicationSettingsService;
import org.enclosurefx.ui.window.DialogWindowManager;
import org.enclosurefx.ui.i18n.Messages;

public final class SettingsDialog {
  private final ApplicationSettingsService settingsService;
  private final DialogWindowManager dialogs;

  public SettingsDialog(ApplicationSettingsService settingsService,
      DialogWindowManager dialogs) {
    this.settingsService = settingsService;
    this.dialogs = dialogs;
  }

  public void show() {
    try {
      var view = FxmlViews.loadWithController(getClass(), "Settings.fxml",
          new SettingsController());
      var root = view.root();
      var controller = view.controller();
      Window owner = Window.getWindows().stream()
          .filter(window -> window.isShowing() && window.isFocused())
          .findFirst()
          .orElse(null);
      dialogs.showApplicationModal(owner, root, Messages.get("settings_title"),
          stage -> {
            stage.setResizable(false);
            controller.configure(stage, settingsService);
          });
    } catch (IOException e) {
      throw new IllegalStateException("Could not open settings dialog", e);
    }
  }
}
