package org.enclosurefx.ui.design;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import org.enclosurefx.ui.units.TextFieldCommit;

import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.ui.actions.DesignActions;
import org.enclosurefx.application.command.UpdateDesignNameCommand;

public final class GeneralPaneController {

  @FXML
  private TextField designName;

  private LoudspeakerDesign design;
  private DesignActions designActions;
  private boolean refreshing;
  private TextFieldCommit<String> nameCommit;

  @FXML
  private void initialize() {
    nameCommit = new TextFieldCommit<>(designName,
        text -> {
          var name = text.trim();
          if (name.isBlank()) throw new IllegalArgumentException("Design name cannot be blank");
          return name;
        }, this::commitDesignName);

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
    if (design == null || refreshing) {
      return;
    }

    nameCommit.tryCommit();
  }

  private void refresh() {
    refreshing = true;

    try {
      designName.setDisable(design == null);

      if (design == null) {
        designName.clear();
        return;
      }

      designName.setText(design.loudspeaker().name());
      nameCommit.synchronize();
    } finally {
      refreshing = false;
    }
  }

  private void clear() {
    refreshing = true;

    try {
      designName.clear();
      nameCommit.synchronize();
      designName.setDisable(true);
    } finally {
      refreshing = false;
    }
  }

  private void commitDesignName(String name) {
    if (design == null || designActions == null || name.isBlank()) return;
    designActions.execute(new UpdateDesignNameCommand(design.id(), name));
  }
}
