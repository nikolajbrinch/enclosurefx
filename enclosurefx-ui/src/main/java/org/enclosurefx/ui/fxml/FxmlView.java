package org.enclosurefx.ui.fxml;

import javafx.scene.Parent;

/** An FXML view and its controller, loaded together. */
public record FxmlView<T extends Parent, C>(T root, C controller) {
}
