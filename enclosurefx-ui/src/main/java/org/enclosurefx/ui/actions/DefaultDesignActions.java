package org.enclosurefx.ui.actions;

import java.util.Objects;
import java.util.function.Supplier;
import javafx.stage.Window;
import org.enclosurefx.domain.loudspeaker.DriverSelection;
import org.enclosurefx.application.command.SelectDriverCommand;
import org.enclosurefx.application.command.ConfigureDriverCommand;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.application.command.WorkspaceCommand;
import org.enclosurefx.ui.design.DesignSelectionPanelController;
import org.enclosurefx.ui.driver.DriverConfigurationDialog;
import org.enclosurefx.ui.driver.DriverSearchDialog;
import org.enclosurefx.ui.window.DialogWindowManager;

public final class DefaultDesignActions implements DesignActions {

  private final DesignSelectionPanelController designSelectionPanelController;
  private final DriverService driverService;
  private final DialogWindowManager dialogWindowManager;
  private final Supplier<Window> ownerSupplier;

  public DefaultDesignActions(DesignSelectionPanelController designSelectionPanelController, DriverService driverService,
      DialogWindowManager dialogWindowManager, Supplier<Window> ownerSupplier) {
    this.designSelectionPanelController = designSelectionPanelController;
    this.driverService = Objects.requireNonNull(driverService);
    this.dialogWindowManager = Objects.requireNonNull(dialogWindowManager);
    this.ownerSupplier = ownerSupplier;
  }

  @Override
  public void execute(WorkspaceCommand command) {
    designSelectionPanelController.executeCommand(command);
  }

  @Override
  public void chooseDriver() {
    var current = designSelectionPanelController.selectedDesignProperty().get();

    if (current == null) {
      return;
    }

    DriverSearchDialog.show(dialogWindowManager, ownerSupplier.get(), driverService).ifPresent(
        entry -> execute(new SelectDriverCommand(current.id(), new DriverSelection(entry.id(), entry.driver()))));
  }

  @Override
  public void configureDriver() {
    var current = designSelectionPanelController.selectedDesignProperty().get();

    if (current == null) {
      return;
    }

    var loudspeaker = current.loudspeaker();

    DriverConfigurationDialog.show(dialogWindowManager, ownerSupplier.get(), loudspeaker.driverConfiguration()).ifPresent(
        configuration -> execute(new ConfigureDriverCommand(current.id(), configuration)));
  }
}
