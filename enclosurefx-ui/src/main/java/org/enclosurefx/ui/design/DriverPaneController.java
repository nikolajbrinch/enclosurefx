package org.enclosurefx.ui.design;

import org.enclosurefx.ui.i18n.Messages;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.enclosurefx.domain.loudspeaker.DriverConfiguration;
import org.enclosurefx.domain.loudspeaker.DriverSelection;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.ParallelDrivers;
import org.enclosurefx.domain.loudspeaker.SeriesDrivers;
import org.enclosurefx.domain.loudspeaker.SingleDriver;
import org.enclosurefx.ui.actions.DesignActions;
import org.jspecify.annotations.Nullable;

public final class DriverPaneController {

  @FXML
  private Label driverLabel;

  @FXML
  private Label driverConfigurationLabel;

  private LoudspeakerDesign design;
  private DesignActions designActions;

  @FXML
  private void initialize() {
    clear();
  }

  public void setDesign(LoudspeakerDesign design) {
    this.design = design;
    refresh();
  }

  public void setDesignActions(DesignActions designActions) {
    this.designActions = designActions;
  }

  public void commitPendingEdits() {
    // No directly editable fields.
  }

  private void refresh() {
    if (design == null) {
      clear();
      return;
    }

    var loudspeaker = design.loudspeaker();

    driverLabel.setText(describe(loudspeaker.driver()));

    driverConfigurationLabel.setText(describe(loudspeaker.driverConfiguration()));
  }

  private void clear() {
    driverLabel.setText(Messages.get("design_driver_pane_no_driver_selected"));

    driverConfigurationLabel.setText(Messages.get("design_driver_pane_no_configuration_selected"));
  }

  @FXML
  private void selectDriver() {
    if (design == null || designActions == null) {
      return;
    }

    designActions.chooseDriver();
  }

  @FXML
  private void configureDriver() {
    if (design == null || designActions == null) {
      return;
    }

    designActions.configureDriver();
  }

  private String describe(@Nullable DriverSelection selection) {
    if (selection == null) {
      return Messages.get("design_driver_pane_no_driver_selected");
    }

    var driver = selection.driver();

    return driver.manufacturer() + " " + driver.model();
  }

  private String describe(DriverConfiguration configuration) {
    return switch (configuration) {
      case SingleDriver ignored -> Messages.get("design_driver_pane_single");
      case SeriesDrivers series -> describeSeries(series);
      case ParallelDrivers parallel -> describeParallel(parallel);
    };
  }

  private String describeSeries(SeriesDrivers series) {
    if (series.configuration() instanceof SingleDriver) {
      return Messages.get("design_driver_pane_series", series.count());
    }

    return Messages.get("design_driver_pane_nested_series", series.count(), describe(series.configuration()));
  }

  private String describeParallel(ParallelDrivers parallel) {
    if (parallel.configuration() instanceof SingleDriver) {
      return Messages.get("design_driver_pane_parallel", parallel.count());
    }

    return Messages.get("design_driver_pane_nested_parallel", parallel.count(), describe(parallel.configuration()));
  }
}
