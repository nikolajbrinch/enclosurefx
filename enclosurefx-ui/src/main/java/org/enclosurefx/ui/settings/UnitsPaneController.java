package org.enclosurefx.ui.settings;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import org.enclosurefx.application.settings.UnitSystem;
import org.enclosurefx.ui.units.UnitProfile;

public final class UnitsPaneController {

  @FXML private RadioButton metricMillimetres;
  @FXML private RadioButton metricCentimetres;
  @FXML private RadioButton imperial;

  @FXML private Label lengthUnit;
  @FXML private Label areaUnit;
  @FXML private Label portVolumeUnit;
  @FXML private Label enclosureVolumeUnit;

  private final ToggleGroup unitsGroup = new ToggleGroup();

  @FXML
  private void initialize() {
    metricMillimetres.setToggleGroup(unitsGroup);
    metricCentimetres.setToggleGroup(unitsGroup);
    imperial.setToggleGroup(unitsGroup);

    unitsGroup.selectedToggleProperty().addListener((observable, oldValue, newValue) -> updatePreview());
    setUnitSystem(UnitSystem.METRIC_MM);
  }

  public void setUnitSystem(UnitSystem system) {
    switch (system) {
      case METRIC_MM -> metricMillimetres.setSelected(true);
      case METRIC_CM -> metricCentimetres.setSelected(true);
      case IMPERIAL -> imperial.setSelected(true);
    }
    updatePreview();
  }

  public UnitSystem unitSystem() {
    if (imperial.isSelected()) {
      return UnitSystem.IMPERIAL;
    }
    if (metricCentimetres.isSelected()) {
      return UnitSystem.METRIC_CM;
    }
    return UnitSystem.METRIC_MM;
  }

  private void updatePreview() {
    var profile = UnitProfile.of(unitSystem());
    lengthUnit.setText(profile.lengthUnit().symbol());
    areaUnit.setText(profile.areaUnit().symbol());
    portVolumeUnit.setText(profile.smallVolumeUnit().symbol());
    enclosureVolumeUnit.setText(profile.enclosureVolumeUnit().symbol());
  }
}
