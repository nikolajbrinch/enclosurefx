package org.enclosurefx.ui.driver;

import org.enclosurefx.ui.i18n.Messages;

import java.io.IOException;
import java.util.Optional;
import org.enclosurefx.ui.fxml.FxmlViews;
import javafx.stage.Window;
import org.enclosurefx.domain.loudspeaker.DriverConfiguration;
import org.enclosurefx.ui.window.DialogWindowManager;

public final class DriverConfigurationDialog {
  private DriverConfigurationDialog() {}

  public static Optional<DriverConfiguration> show(
      DialogWindowManager dialogs, Window owner, DriverConfiguration configuration) {
    try {
      var view = FxmlViews.load(DriverConfigurationDialog.class,
          "DriverConfigurationDialog.fxml", DriverConfigurationDialogController.class);
      var root = view.root();
      var controller = view.controller();
      controller.setConfiguration(configuration);
      dialogs.showAndWait(owner, root, Messages.get("driver_configuration_title"));
      return Optional.ofNullable(controller.result());
    } catch (IOException e) {
      throw new IllegalStateException("Unable to load driver configuration dialog", e);
    }
  }
}
