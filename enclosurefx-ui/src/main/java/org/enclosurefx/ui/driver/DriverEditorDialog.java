package org.enclosurefx.ui.driver;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.enclosurefx.ui.fxml.FxmlViews;
import javafx.scene.Parent;
import javafx.stage.Window;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.ui.window.DialogWindowManager;
import org.enclosurefx.ui.i18n.Messages;

public final class DriverEditorDialog {

  private DriverEditorDialog() {
  }

  private static Optional<DriverCatalogEntry> show(DialogWindowManager dialogWindowManager, Window owner, List<String> manufacturers,
      DriverCatalogEntry template, String title, boolean editing) {
    try {
      var view = FxmlViews.load(DriverEditorDialog.class, "DriverEditorDialog.fxml",
          DriverEditorDialogController.class);
      Parent root = view.root();
      var controller = view.controller();

      controller.setManufacturers(manufacturers);
      controller.setTemplate(template);
      controller.setEditing(editing);

      dialogWindowManager.showAndWait(owner, root, title);

      return controller.result();

    } catch (IOException exception) {
      throw new RuntimeException("Unable to open driver editor", exception);
    }
  }

  public static Optional<DriverCatalogEntry> create(DialogWindowManager dialogWindowManager, Window owner, List<String> manufacturers) {
    return show(dialogWindowManager, owner, manufacturers, null, Messages.get("driver_editor_new_title"), false);
  }

  public static Optional<DriverCatalogEntry> duplicate(DialogWindowManager dialogWindowManager, Window owner, List<String> manufacturers,
      DriverCatalogEntry driver) {
    return show(dialogWindowManager, owner, manufacturers, driver, Messages.get("driver_editor_duplicate_title"), false);
  }

  public static Optional<DriverCatalogEntry> edit(DialogWindowManager dialogWindowManager, Window owner, List<String> manufacturers,
      DriverCatalogEntry driver) {
    return show(dialogWindowManager, owner, manufacturers, driver, Messages.get("driver_editor_edit_title"), true);
  }
}
