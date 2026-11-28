package org.enclosurefx.ui.design;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

record DesignListCellContent(CheckBox checkBox, Button colourButton,
                             Rectangle colourSwatch, Button lineButton,
                             Line linePreview, Label label, HBox root) {

  static DesignListCellContent create() {
    var checkBox = new CheckBox();

    var colourSwatch = new Rectangle(12, 12);
    colourSwatch.setArcWidth(2);
    colourSwatch.setArcHeight(2);
    var colourButton = new Button();
    colourButton.setGraphic(colourSwatch);
    colourButton.getStyleClass().addAll("design-swatch-button", "design-colour-button");

    var linePreview = new Line(2, 6, 18, 6);
    linePreview.setStrokeWidth(2);
    linePreview.getStyleClass().add("design-line-preview-stroke");
    var lineIndicator = new StackPane(linePreview);
    lineIndicator.setMinSize(20, 12);
    lineIndicator.setPrefSize(20, 12);
    lineIndicator.setMaxSize(20, 12);
    lineIndicator.setMouseTransparent(true);
    var lineButton = new Button();
    lineButton.setGraphic(lineIndicator);
    lineButton.getStyleClass().addAll("design-swatch-button", "design-line-button");

    var label = new Label();
    var root = new HBox(5, checkBox, colourButton, lineButton, label);
    root.setAlignment(Pos.CENTER_LEFT);
    return new DesignListCellContent(checkBox, colourButton, colourSwatch,
        lineButton, linePreview, label, root);
  }
}
