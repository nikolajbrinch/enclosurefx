package org.enclosurefx.ui.window;

import java.util.Objects;
import java.util.function.Consumer;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.enclosurefx.ui.appearance.AppearanceManager;

public final class DialogWindowManager {
  private final AppearanceManager appearanceManager;

  public DialogWindowManager(AppearanceManager appearanceManager) {
    this.appearanceManager = Objects.requireNonNull(appearanceManager);
  }

  public void showAndWait(Window owner, Parent root, String title) {
    show(owner, root, title, true, owner == null ? Modality.APPLICATION_MODAL : Modality.WINDOW_MODAL, stage -> {});
  }

  public void show(Window owner, Parent root, String title, Consumer<Stage> configure) {
    show(owner, root, title, false, owner == null ? Modality.APPLICATION_MODAL : Modality.WINDOW_MODAL, configure);
  }

  public void showApplicationModal(Window owner, Parent root, String title,
      Consumer<Stage> configure) {
    show(owner, root, title, false, Modality.APPLICATION_MODAL, configure);
  }

  private void show(Window owner, Parent root, String title, boolean wait,
      Modality modality, Consumer<Stage> configure) {
    var stage = new Stage();
    if (owner != null) stage.initOwner(owner);
    stage.initModality(modality);
    stage.setTitle(title);
    var scene = new Scene(root);
    appearanceManager.register(scene);
    stage.setScene(scene);
    stage.setOnHidden(event -> appearanceManager.unregister(scene));
    scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
      if (event.getCode() == KeyCode.ESCAPE && !event.isConsumed()) {
        stage.close();
        event.consume();
      }
    });
    configure.accept(stage);
    if (wait) stage.showAndWait();
    else stage.show();
  }
}
