package org.enclosurefx.ui.settings;

import org.enclosurefx.ui.i18n.Messages;

import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import org.enclosurefx.workspace.graph.GridPreferences;

public final class GraphGridPane extends VBox {
  private final CheckBox xMajor = new CheckBox(Messages.get("settings_grid_x_major"));
  private final CheckBox xMinor = new CheckBox(Messages.get("settings_grid_x_minor"));
  private final CheckBox yMajor = new CheckBox(Messages.get("settings_grid_y_major"));
  private final CheckBox yMinor = new CheckBox(Messages.get("settings_grid_y_minor"));

  public GraphGridPane() {
    setSpacing(20);
    var heading = new Label(Messages.get("settings_grid_heading"));
    heading.getStyleClass().add("settings-heading");
    getChildren().addAll(heading, new Separator(),
        section(Messages.get("settings_grid_x_title"), xMajor, xMinor),
        section(Messages.get("settings_grid_y_title"), yMajor, yMinor));
  }

  private static VBox section(String title, CheckBox major, CheckBox minor) {
    var label = new Label(title);
    label.getStyleClass().add("settings-section-title");
    var section = new VBox(12, label, major, minor);
    section.getStyleClass().add("settings-section");
    return section;
  }

  public void setPreferences(GridPreferences preferences) {
    xMajor.setSelected(preferences.xMajor());
    xMinor.setSelected(preferences.xMinor());
    yMajor.setSelected(preferences.yMajor());
    yMinor.setSelected(preferences.yMinor());
  }

  public GridPreferences preferences() {
    return new GridPreferences(xMajor.isSelected(), xMinor.isSelected(),
        yMajor.isSelected(), yMinor.isSelected());
  }
}
