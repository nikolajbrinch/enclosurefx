package org.enclosurefx.ui.design;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;

/** Controller fixture for exercising FXML injection without a JavaFX stage. */
public final class FxmlFixtureController {
  @FXML private VBox content;

  public VBox content() {
    return content;
  }
}
