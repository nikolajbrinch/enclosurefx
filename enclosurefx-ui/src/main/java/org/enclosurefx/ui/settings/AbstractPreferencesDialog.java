package org.enclosurefx.ui.settings;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public abstract class AbstractPreferencesDialog {
  @FXML private Button applyButton;
  @FXML private Button okButton;
  private final BooleanProperty valid = new SimpleBooleanProperty(true);
  protected Stage stage;

  protected void configureDialog(Stage stage) {
    this.stage = stage;
    applyButton.disableProperty().bind(valid.not());
    okButton.disableProperty().bind(valid.not());
  }

  protected BooleanProperty validProperty() {
    return valid;
  }

  protected abstract boolean applyPreferences();

  @FXML
  protected final void apply() {
    if (valid.get()) applyPreferences();
  }

  @FXML
  protected final void ok() {
    if (valid.get() && applyPreferences()) stage.close();
  }

  @FXML
  protected final void cancel() {
    stage.close();
  }
}
