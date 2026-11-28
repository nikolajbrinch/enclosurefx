package org.enclosurefx.ui.settings;

import org.enclosurefx.ui.i18n.Messages;

import java.util.EnumMap;
import java.util.Map;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.css.PseudoClass;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.util.StringConverter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import org.enclosurefx.workspace.graph.AxisRange;
import org.enclosurefx.workspace.graph.GraphPreferences;
import org.enclosurefx.workspace.graph.GraphType;
import org.enclosurefx.workspace.graph.XAxisPreferences;
import org.enclosurefx.workspace.graph.YAxisPreferences;

/** Editor for a workspace's graph-axis preferences. */
public final class GraphAxisPane extends VBox {

  private static final PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");
  private final BooleanProperty valid = new SimpleBooleanProperty(true);

  public BooleanProperty validProperty() {
    return valid;
  }

  private record Input(String min, String max) {
    static Input from(AxisRange range) {
      return range.isAuto() ? new Input("", "")
          : new Input(range.minimum().toString(), range.maximum().toString());
    }

    AxisRange toRange() {
      return new AxisRange(parse(min), parse(max));
    }

    private static Double parse(String text) {
      return text.isBlank() ? null : Double.parseDouble(text.trim().replace(',', '.'));
    }
  }

  private final RadioButton allX = new RadioButton(Messages.get("settings_axis_all_x"));
  private final RadioButton individualX = new RadioButton(Messages.get("settings_axis_individual_x"));
  private final RadioButton allY = new RadioButton(Messages.get("settings_axis_all_y"));
  private final RadioButton individualY = new RadioButton(Messages.get("settings_axis_individual_y"));
  private final ComboBox<GraphType> xType = new ComboBox<>();
  private final ComboBox<GraphType> yType = new ComboBox<>();
  private final TextField xMin = new TextField();
  private final TextField xMax = new TextField();
  private final TextField yMin = new TextField();
  private final TextField yMax = new TextField();
  private final Label xMinError = errorLabel();
  private final Label xMaxError = errorLabel();
  private final Label yMinError = errorLabel();
  private final Label yMaxError = errorLabel();
  private final Map<GraphType, Input> xRanges = new EnumMap<>(GraphType.class);
  private final Map<GraphType, Input> yRanges = new EnumMap<>(GraphType.class);

  private Input sharedX = Input.from(AxisRange.auto());
  private GraphType selectedX = GraphType.RESPONSE;
  private GraphType selectedY = GraphType.RESPONSE;
  private boolean perTypeX;
  private boolean perTypeY;
  private boolean loading;

  public GraphAxisPane() {
    setSpacing(20);

    var heading = new Label(Messages.get("settings_axis_heading"));
    heading.getStyleClass().add("settings-heading");
    getChildren().addAll(heading, new Separator());

    var xSelector = new HBox(12, new Label(Messages.get("settings_axis_x_graph_type")), xType);
    xSelector.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
    xSelector.visibleProperty().bind(individualX.selectedProperty());
    xSelector.managedProperty().bind(xSelector.visibleProperty());

    var xSection = section(Messages.get("settings_axis_x_title"),
        allX, individualX, xSelector, bounds(xMin, xMax, xMinError, xMaxError, "Hz"));

    var ySelector = new HBox(12, new Label(Messages.get("settings_axis_y_graph_type")), yType);
    ySelector.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
    var yDetails = new VBox(12, ySelector, bounds(yMin, yMax, yMinError, yMaxError, ""));
    yDetails.visibleProperty().bind(individualY.selectedProperty());
    yDetails.managedProperty().bind(yDetails.visibleProperty());

    var ySection = section(Messages.get("settings_axis_y_title"),
        allY, individualY, yDetails);

    var hint = new Label(Messages.get("settings_axis_hint"));
    hint.setWrapText(true);
    hint.getStyleClass().add("settings-hint");
    getChildren().addAll(xSection, ySection, hint);

    allX.setToggleGroup(new ToggleGroup());
    individualX.setToggleGroup(allX.getToggleGroup());
    allY.setToggleGroup(new ToggleGroup());
    individualY.setToggleGroup(allY.getToggleGroup());
    var graphConverter = new StringConverter<GraphType>() {
      @Override public String toString(GraphType value) {
        return value == null ? "" : Messages.get("graph_type_" + value.name().toLowerCase(java.util.Locale.ROOT));
      }
      @Override public GraphType fromString(String text) {
        throw new UnsupportedOperationException("Graph type is selected, not entered");
      }
    };
    xType.setConverter(graphConverter);
    yType.setConverter(graphConverter);
    xType.getItems().setAll(GraphType.values());
    yType.getItems().setAll(GraphType.values());
    xType.setValue(selectedX);
    yType.setValue(selectedY);

    xType.valueProperty().addListener((obs, before, after) -> {
      if (loading) return;
      saveX();
      selectedX = after;
      loadX();
      validate();
    });
    for (var field : new TextField[]{xMin, xMax, yMin, yMax}) {
      field.textProperty().addListener((obs, before, after) -> validate());
    }

    yType.valueProperty().addListener((obs, before, after) -> {
      if (loading) return;
      saveY();
      selectedY = after;
      loadY();
      validate();
    });
    individualX.selectedProperty().addListener((obs, before, after) -> {
      if (loading) return;
      saveX();
      perTypeX = after;
      loadX();
      validate();
    });
    individualY.selectedProperty().addListener((obs, before, after) -> {
      if (loading) return;
      saveY();
      perTypeY = after;
      loadY();
      validate();
    });
  }

  private static VBox section(String title, javafx.scene.Node... controls) {
    var header = new Label(title);
    header.getStyleClass().add("settings-section-title");

    var body = new VBox(12);
    body.getChildren().addAll(controls);

    var section = new VBox(12, header, body);
    section.getStyleClass().add("settings-section");
    return section;
  }

  private static Label errorLabel() {
    var label = new Label();
    label.getStyleClass().add("settings-error");
    label.setWrapText(true);
    label.managedProperty().bind(label.visibleProperty());
    label.visibleProperty().bind(label.textProperty().isNotEmpty());
    return label;
  }

  private static HBox bounds(TextField minimum, TextField maximum,
      Label minimumError, Label maximumError, String unit) {
    var min = new VBox(6, new Label(unit.isEmpty() ? Messages.get("settings_axis_minimum") : Messages.get("settings_axis_minimum_with_unit", unit)), minimum, minimumError);
    var max = new VBox(6, new Label(unit.isEmpty() ? Messages.get("settings_axis_maximum") : Messages.get("settings_axis_maximum_with_unit", unit)), maximum, maximumError);
    HBox.setHgrow(min, Priority.ALWAYS);
    HBox.setHgrow(max, Priority.ALWAYS);
    minimum.setMaxWidth(Double.MAX_VALUE);
    maximum.setMaxWidth(Double.MAX_VALUE);
    var row = new HBox(12, min, max);
    row.setFillHeight(true);
    return row;
  }

  public void setPreferences(GraphPreferences preferences) {
    loading = true;
    xRanges.clear();
    yRanges.clear();
    preferences.x().perType().forEach((type, range) -> xRanges.put(type, Input.from(range)));
    preferences.y().perType().forEach((type, range) -> yRanges.put(type, Input.from(range)));
    sharedX = Input.from(preferences.x().all().isAuto()
        ? XAxisPreferences.defaults().all() : preferences.x().all());
    perTypeX = preferences.x().individual();
    perTypeY = preferences.y().individual();
    (perTypeX ? individualX : allX).setSelected(true);
    (perTypeY ? individualY : allY).setSelected(true);
    loading = false;
    loadX();
    loadY();
    validate();
  }

  private void validate() {
    boolean xOk = validatePair(xMin, xMax, xMinError, xMaxError, true);
    boolean yOk = !perTypeY || validatePair(yMin, yMax, yMinError, yMaxError, false);
    if (!perTypeY) {
      yMin.pseudoClassStateChanged(INVALID, false);
      yMax.pseudoClassStateChanged(INVALID, false);
      yMinError.setText("");
      yMaxError.setText("");
    }
    valid.set(xOk && yOk);
  }

  private static boolean validatePair(TextField minimum, TextField maximum,
      Label minError, Label maxError, boolean logarithmic) {
    Double min = parse(minimum.getText());
    Double max = parse(maximum.getText());
    String minMessage = "";
    String maxMessage = "";

    if (!minimum.getText().isBlank() && min == null)
      minMessage = Messages.get("settings_axis_minimum_invalid");
    else if (min != null && (logarithmic && min <= 0))
      minMessage = Messages.get("settings_axis_minimum_positive");
    if (!maximum.getText().isBlank() && max == null)
      maxMessage = Messages.get("settings_axis_maximum_invalid");
    else if (max != null && (logarithmic && max <= 0))
      maxMessage = Messages.get("settings_axis_maximum_positive");

    if (minMessage.isEmpty() && maxMessage.isEmpty()) {
      if (min == null && max != null) minMessage = Messages.get("settings_axis_minimum_required");
      else if (max == null && min != null) maxMessage = Messages.get("settings_axis_maximum_required");
      else if (min != null && max != null && min >= max)
        maxMessage = Messages.get("settings_axis_maximum_greater");
    }
    minError.setText(minMessage);
    maxError.setText(maxMessage);
    minimum.pseudoClassStateChanged(INVALID, !minMessage.isEmpty());
    maximum.pseudoClassStateChanged(INVALID, !maxMessage.isEmpty());
    return minMessage.isEmpty() && maxMessage.isEmpty();
  }

  private static Double parse(String value) {
    if (value.isBlank()) return null;
    try {
      double result = Double.parseDouble(value.trim().replace(',', '.'));
      return Double.isFinite(result) ? result : null;
    } catch (NumberFormatException e) {
      return null;
    }
  }

  public GraphPreferences preferences() {
    saveX();
    saveY();
    var x = new EnumMap<GraphType, AxisRange>(GraphType.class);
    xRanges.forEach((type, input) -> {
      try { x.put(type, positiveRange(input)); }
      catch (IllegalArgumentException ignored) { /* Inactive invalid draft is not applied. */ }
    });
    var y = new EnumMap<GraphType, AxisRange>(GraphType.class);
    yRanges.forEach((type, input) -> {
      try { y.put(type, input.toRange()); }
      catch (IllegalArgumentException ignored) { /* Inactive invalid draft is not applied. */ }
    });
    return new GraphPreferences(
        new XAxisPreferences(perTypeX,
            perTypeX ? validOrDefault(sharedX) : positiveRange(sharedX), x),
        new YAxisPreferences(perTypeY, y));
  }

  private static AxisRange validOrDefault(Input input) {
    try { return positiveRange(input); }
    catch (IllegalArgumentException ignored) { return XAxisPreferences.defaults().all(); }
  }

  private static AxisRange positiveRange(Input input) {
    var range = input.toRange();
    if (!range.isAuto() && range.minimum() <= 0)
      throw new IllegalArgumentException("Logarithmic frequency bounds must be positive");
    return range;
  }

  private void saveX() {
    var input = new Input(xMin.getText(), xMax.getText());
    if (perTypeX) {
      xRanges.put(selectedX, input);
    } else {
      sharedX = input;
    }
  }

  private void saveY() {
    if (perTypeY) {
      yRanges.put(selectedY, new Input(yMin.getText(), yMax.getText()));
    }
  }

  private void loadX() {
    var input = perTypeX ? xRanges.getOrDefault(selectedX, Input.from(AxisRange.auto())) : sharedX;
    xMin.setText(input.min());
    xMax.setText(input.max());
    xType.setDisable(!perTypeX);
  }

  private void loadY() {
    var input = perTypeY ? yRanges.getOrDefault(selectedY, Input.from(AxisRange.auto()))
        : Input.from(AxisRange.auto());
    yMin.setText(input.min());
    yMax.setText(input.max());
    yType.setDisable(!perTypeY);
    yMin.setDisable(!perTypeY);
    yMax.setDisable(!perTypeY);
  }
}
