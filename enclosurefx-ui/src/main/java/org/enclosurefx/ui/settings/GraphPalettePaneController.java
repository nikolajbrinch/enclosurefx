package org.enclosurefx.ui.settings;

import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.util.StringConverter;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.Locale;
import org.enclosurefx.application.settings.ApplicationPreferences;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import org.enclosurefx.ui.i18n.Messages;
import org.enclosurefx.workspace.graph.DesignColourPalette;

/** Application-level palette: workspaces store slot indexes, never RGB values. */
public final class GraphPalettePaneController {
  @FXML private GridPane paletteGrid;
  @FXML private Spinner<Double> lineWidthSpinner;
  private final List<ColorPicker> editors = new ArrayList<>();

  @FXML
  private void initialize() {
    var valueFactory = new SpinnerValueFactory.DoubleSpinnerValueFactory(
        0.25, 10.0, ApplicationPreferences.DEFAULT_GRAPH_LINE_WIDTH, 0.25);
    valueFactory.setConverter(new StringConverter<>() {
      @Override public String toString(Double value) {
        if (value == null) return "";
        var format = NumberFormat.getNumberInstance(Locale.getDefault());
        format.setMaximumFractionDigits(2);
        format.setMinimumFractionDigits(0);
        return format.format(value);
      }
      @Override public Double fromString(String text) {
        var format = NumberFormat.getNumberInstance(Locale.getDefault());
        var position = new ParsePosition(0);
        var number = format.parse(text.trim(), position);
        if (number == null || position.getIndex() != text.trim().length())
          throw new IllegalArgumentException("Invalid graph line width: " + text);
        var value = number.doubleValue();
        if (!Double.isFinite(value) || value < 0.25 || value > 10.0)
          throw new IllegalArgumentException("Graph line width outside 0.25–10: " + text);
        return value;
      }
    });
    lineWidthSpinner.setValueFactory(valueFactory);
    lineWidthSpinner.setEditable(true);
    lineWidthSpinner.getEditor().focusedProperty().addListener((observable, wasFocused, focused) -> {
      if (!focused) commitLineWidth();
    });
    for (int index = 0; index < DesignColourPalette.COLOURS.size(); index++) {
      var picker = new ColorPicker(Color.web(DesignColourPalette.COLOURS.get(index)));
      picker.setPrefWidth(128);
      picker.setAccessibleText(Messages.get("settings_graph_palette_entry", index + 1));
      var name = new Label(Messages.get("settings_graph_palette_entry", index + 1));
      int column = (index / 8) * 2;
      int row = index % 8;
      paletteGrid.add(name, column, row);
      paletteGrid.add(picker, column + 1, row);
      editors.add(picker);
    }

  }

  private void commitLineWidth() {
    var factory = lineWidthSpinner.getValueFactory();
    try {
      factory.setValue(factory.getConverter().fromString(lineWidthSpinner.getEditor().getText()));
    } catch (IllegalArgumentException invalid) {
      lineWidthSpinner.getEditor().setText(factory.getConverter().toString(factory.getValue()));
    }
  }

  public void setLineWidth(double value) {
    lineWidthSpinner.getValueFactory().setValue(value);
  }

  public double lineWidth() {
    commitLineWidth();
    return lineWidthSpinner.getValue();
  }

  public void setPalette(List<String> palette) {
    if (palette.size() != editors.size()) {
      throw new IllegalArgumentException("Unexpected graph palette size");
    }
    for (int i = 0; i < editors.size(); i++) {
      editors.get(i).setValue(Color.web(palette.get(i)));
    }
  }

  public List<String> palette() {
    return editors.stream().map(editor -> {
      var c = editor.getValue();
      return "#%02X%02X%02X".formatted(
          Math.round(c.getRed() * 255),
          Math.round(c.getGreen() * 255),
          Math.round(c.getBlue() * 255));
    }).toList();
  }

  @FXML
  private void restoreDefaults() {
    setPalette(DesignColourPalette.COLOURS);
    setLineWidth(ApplicationPreferences.DEFAULT_GRAPH_LINE_WIDTH);
  }
}
