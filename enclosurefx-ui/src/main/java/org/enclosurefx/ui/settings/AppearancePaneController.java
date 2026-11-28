package org.enclosurefx.ui.settings;

import javafx.fxml.FXML;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import org.enclosurefx.application.settings.Appearance;

/** Application theme only; graph palettes are edited on the Graphs settings page. */
public final class AppearancePaneController {
  @FXML private RadioButton systemAppearance;
  @FXML private RadioButton lightAppearance;
  @FXML private RadioButton darkAppearance;

  private final ToggleGroup appearanceGroup = new ToggleGroup();

  @FXML
  private void initialize() {
    systemAppearance.setToggleGroup(appearanceGroup);
    lightAppearance.setToggleGroup(appearanceGroup);
    darkAppearance.setToggleGroup(appearanceGroup);
  }

  public void setAppearance(Appearance appearance) {
    switch (appearance) {
      case SYSTEM -> systemAppearance.setSelected(true);
      case LIGHT -> lightAppearance.setSelected(true);
      case DARK -> darkAppearance.setSelected(true);
    }
  }

  public Appearance appearance() {
    if (darkAppearance.isSelected()) return Appearance.DARK;
    if (lightAppearance.isSelected()) return Appearance.LIGHT;
    return Appearance.SYSTEM;
  }
}
