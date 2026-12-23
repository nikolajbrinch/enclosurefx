package org.enclosurefx.ui.driver;

import org.enclosurefx.ui.i18n.Messages;

import java.io.IOException;
import java.util.Optional;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Window;
import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.ui.window.DialogWindowManager;

public final class DriverSearchDialog {

  private DriverSearchDialog() {
  }

  public static Optional<DriverCatalogEntry> show(DialogWindowManager dialogWindowManager, Window owner,
      DriverService driverService) {
    try {
      var loader = new FXMLLoader(DriverSearchDialog.class.getResource("/org/enclosurefx/ui/driver/DriverSearchDialog.fxml"), Messages.bundle());

      Parent root = loader.load();

      var controller = loader.<DriverSearchController>getController();

      controller.setDriverService(driverService);

      controller.setDialogWindowManager(dialogWindowManager);

      dialogWindowManager.showAndWait(owner, root, Messages.get("driver_search_title"));

      return controller.selectedDriver();

    } catch (IOException exception) {
      throw new RuntimeException("Unable to open driver search", exception);
    }
  }
}
