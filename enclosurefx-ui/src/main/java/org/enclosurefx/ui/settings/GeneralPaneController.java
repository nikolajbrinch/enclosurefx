package org.enclosurefx.ui.settings;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.util.StringConverter;
import org.enclosurefx.application.settings.CalculationPrecision;
import org.enclosurefx.ui.i18n.Messages;

/** General application preferences, including startup behaviour. */
public final class GeneralPaneController {
  @FXML private CheckBox reopenRecentWorkspace;
  @FXML private ComboBox<CalculationPrecision> calculationPrecision;

  @FXML
  private void initialize() {
    calculationPrecision.getItems().setAll(CalculationPrecision.values());
    calculationPrecision.setConverter(new StringConverter<>() {
      @Override
      public String toString(CalculationPrecision precision) {
        if (precision == null) {
          return "";
        }
        return Messages.get(switch (precision) {
          case FAST -> "settings_precision_fast";
          case PRECISE -> "settings_precision_precise";
          case ULTRA_PRECISE -> "settings_precision_ultra_precise";
        });
      }

      @Override
      public CalculationPrecision fromString(String text) {
        throw new UnsupportedOperationException("Precision is selection-only");
      }
    });
  }

  public void setCalculationPrecision(CalculationPrecision precision) {
    calculationPrecision.setValue(precision);
  }

  public CalculationPrecision calculationPrecision() {
    return calculationPrecision.getValue();
  }

  public void setOpenRecentWorkspaceOnStartup(boolean enabled) {
    reopenRecentWorkspace.setSelected(enabled);
  }

  public boolean openRecentWorkspaceOnStartup() {
    return reopenRecentWorkspace.isSelected();
  }
}
