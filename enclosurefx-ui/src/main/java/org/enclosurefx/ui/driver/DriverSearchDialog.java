package org.enclosurefx.ui.driver;

import org.enclosurefx.ui.i18n.Messages;

import java.io.IOException;
import java.util.Optional;
import org.enclosurefx.ui.fxml.FxmlViews;
import javafx.scene.Parent;
import javafx.stage.Window;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.DriverService;
import org.enclosurefx.ui.window.DialogWindowManager;

public final class DriverSearchDialog {

  private DriverSearchDialog() {
  }

  public static Optional<DriverCatalogEntry> show(DialogWindowManager dialogWindowManager, Window owner,
      DriverService driverService) {
    try {
      var view = FxmlViews.load(DriverSearchDialog.class, "DriverSearchDialog.fxml",
          DriverSearchController.class);
      Parent root = view.root();
      var controller = view.controller();

      controller.setDriverService(driverService);

      controller.setDialogWindowManager(dialogWindowManager);

      dialogWindowManager.showAndWait(owner, root, Messages.get("driver_search_title"));

      return controller.selectedDriver();

    } catch (IOException exception) {
      throw new RuntimeException("Unable to open driver search", exception);
    }
  }
}
