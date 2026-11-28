package org.enclosurefx.ui.platform;

import java.util.function.Consumer;

import javafx.animation.PauseTransition;
import javafx.beans.value.ChangeListener;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.enclosurefx.workspace.WindowBounds;

public final class WorkspaceWindowBoundsListener {

  private static final Duration DEBOUNCE = Duration.millis(250);

  private final Stage stage;
  private final Consumer<WindowBounds> consumer;
  private final PauseTransition debounce = new PauseTransition(DEBOUNCE);

  private final ChangeListener<Boolean> focusListener = (observable, oldValue, focused) -> {
    if (focused) {
      scheduleSave();
    }
  };

  private final ChangeListener<Number> boundsListener = (observable, oldValue, newValue) -> scheduleSaveIfFocused();

  public WorkspaceWindowBoundsListener(Stage stage, Consumer<WindowBounds> consumer) {
    this.stage = stage;
    this.consumer = consumer;

    debounce.setOnFinished(event -> save());
  }

  public void install() {
    stage.xProperty().addListener(boundsListener);
    stage.yProperty().addListener(boundsListener);
    stage.widthProperty().addListener(boundsListener);
    stage.heightProperty().addListener(boundsListener);

    stage.focusedProperty().addListener(focusListener);
  }

  public void uninstall() {
    debounce.stop();
    stage.xProperty().removeListener(boundsListener);
    stage.yProperty().removeListener(boundsListener);
    stage.widthProperty().removeListener(boundsListener);
    stage.heightProperty().removeListener(boundsListener);
    stage.focusedProperty().removeListener(focusListener);
  }

  private void scheduleSaveIfFocused() {
    if (stage.isFocused()) {
      scheduleSave();
    }
  }

  private void scheduleSave() {
    debounce.playFromStart();
  }

  private void save() {
    consumer.accept(new WindowBounds(stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight()));
  }
}
