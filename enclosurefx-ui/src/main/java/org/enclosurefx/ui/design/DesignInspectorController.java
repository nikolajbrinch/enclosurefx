package org.enclosurefx.ui.design;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.ui.actions.DesignActions;

public final class DesignInspectorController {

  @FXML
  private GeneralPaneController generalPaneController;

  @FXML
  private DriverPaneController driverPaneController;

  @FXML
  private EnclosurePaneController enclosurePaneController;

  @FXML
  private PortPaneController portPaneController;

  @FXML
  private LossesPaneController lossesPaneController;

  @FXML
  private SignalPaneController signalPaneController;

  @FXML
  private FilterPaneController filterPaneController;

  @FXML
  private VBox inspector;

  private LoudspeakerDesign design;

  @FXML
  private void initialize() {
    inspector.setDisable(true);
  }

  public void setDesign(LoudspeakerDesign design) {
    this.design = design;

    inspector.setDisable(design == null);

    generalPaneController.setDesign(design);
    driverPaneController.setDesign(design);
    enclosurePaneController.setDesign(design);
    portPaneController.setDesign(design);
    lossesPaneController.setDesign(design);
    signalPaneController.setDesign(design);
    filterPaneController.setDesign(design);
  }

  public void setDesignActions(DesignActions designActions) {
    generalPaneController.setDesignActions(designActions);
    driverPaneController.setDesignActions(designActions);
    enclosurePaneController.setDesignActions(designActions);
    portPaneController.setDesignActions(designActions);
    lossesPaneController.setDesignActions(designActions);
    signalPaneController.setDesignActions(designActions);
    filterPaneController.setDesignActions(designActions);
  }

  public void commitPendingEdits() {
    if (design == null) {
      return;
    }

    generalPaneController.commitPendingEdits();
    driverPaneController.commitPendingEdits();
    enclosurePaneController.commitPendingEdits();
    portPaneController.commitPendingEdits();
    lossesPaneController.commitPendingEdits();
    signalPaneController.commitPendingEdits();
    filterPaneController.commitPendingEdits();
  }
}
