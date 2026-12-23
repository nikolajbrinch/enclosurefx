package org.enclosurefx.ui.design;

import static org.enclosurefx.domain.parameter.Parameters.calculated;
import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;

import java.util.Optional;
import java.util.function.Function;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import org.enclosurefx.domain.parameter.CalculatedValue;
import org.enclosurefx.physics.calculations.CalculationInputs;
import javafx.scene.control.TitledPane;
import javafx.util.StringConverter;
import org.enclosurefx.ui.i18n.Messages;

import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.domain.port.EndCorrectionCoefficient;
import org.enclosurefx.domain.port.EndCorrectionCoefficients;
import org.enclosurefx.domain.port.FlaredTermination;
import org.enclosurefx.domain.port.FlushTermination;
import org.enclosurefx.domain.port.FreeTermination;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.PortGeometry;
import org.enclosurefx.domain.port.PortInletTermination;
import org.enclosurefx.domain.port.PortOutletTermination;
import org.enclosurefx.domain.port.RectangularPortGeometry;
import org.enclosurefx.domain.port.UserDefinedTermination;
import org.enclosurefx.domain.port.WallAdjacentTermination;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Value;
import org.enclosurefx.physics.formulas.AcousticConstants;
import org.enclosurefx.physics.vented.calculations.PortCalculator;
import org.enclosurefx.ui.ValueFormatter;
import org.enclosurefx.ui.actions.DesignActions;
import org.enclosurefx.application.command.UpdatePortGeometryCommand;
import org.enclosurefx.application.command.UpdatePortWidthCommand;
import org.enclosurefx.application.command.UpdatePortHeightCommand;
import org.enclosurefx.application.command.UpdatePortDiameterCommand;
import org.enclosurefx.application.command.UpdatePortLengthCommand;
import org.enclosurefx.application.command.UpdatePortInletTerminationCommand;
import org.enclosurefx.application.command.UpdatePortOutletTerminationCommand;
import org.enclosurefx.application.command.UpdatePortInletEndCorrectionCommand;
import org.enclosurefx.application.command.UpdatePortOutletEndCorrectionCommand;
import org.enclosurefx.application.command.UpdatePortInletFlareRadiusCommand;
import org.enclosurefx.application.command.UpdatePortOutletFlareRadiusCommand;
import org.enclosurefx.application.command.UpdatePortInletWallCountCommand;
import org.enclosurefx.ui.units.QuantityField;
import org.enclosurefx.ui.units.TextFieldCommit;

public final class PortPaneController {

  private enum TerminationChoice {
    FLARED, FLUSH, FREE, WALL_ADJACENT, USER_DEFINED
  }

  private final ValueFormatter formatter = new ValueFormatter();

  private final PortCalculator portCalculator = new PortCalculator();

  @FXML
  private TitledPane portPane;

  @FXML
  private ComboBox<UpdatePortGeometryCommand.Type> portGeometry;

  @FXML
  private Label portWidthLabel;

  @FXML
  private QuantityField<Length> portWidth;

  @FXML
  private Label portWidthUnit;

  @FXML
  private Label portHeightLabel;

  @FXML
  private QuantityField<Length> portHeight;

  @FXML
  private Label portHeightUnit;

  @FXML
  private Label portDiameterLabel;

  @FXML
  private QuantityField<Length> portDiameter;

  @FXML
  private Label portDiameterUnit;

  @FXML
  private QuantityField<Length> portLength;

  @FXML
  private QuantityField<Area> portArea;

  @FXML
  private QuantityField<Volume> portVolume;

  @FXML
  private ComboBox<TerminationChoice> portInletTermination;

  @FXML private Label portLengthUnit;
  @FXML private Label portAreaUnit;
  @FXML private Label portVolumeUnit;

  @FXML
  private TextField portInletEndCorrection;

  @FXML
  private Label portInletTerminationWallCountLabel;

  @FXML
  private Spinner<Integer> portInletTerminationWallCount;

  @FXML
  private Label portInletFlaredRadiusLabel;

  @FXML
  private QuantityField<Length> portInletFlaredRadius;

  @FXML
  private Label portInletFlaredUnit;

  @FXML
  private ComboBox<TerminationChoice> portOutletTermination;

  @FXML
  private TextField portOutletEndCorrection;

  @FXML
  private Label portOutletFlaredRadiusLabel;

  @FXML
  private QuantityField<Length> portOutletFlaredRadius;

  @FXML
  private Label portOutletFlaredUnit;

  private LoudspeakerDesign design;
  private DesignActions designActions;


  // UI-only, per-design selections; not part of the persisted physical model.
  private final Map<LoudspeakerDesignId, EnumMap<UpdatePortGeometryCommand.Type, PortGeometry>>
      rememberedGeometries = new HashMap<>();

  private boolean refreshing;
  private TextFieldCommit<EndCorrectionCoefficient> inletCorrectionCommit;
  private TextFieldCommit<EndCorrectionCoefficient> outletCorrectionCommit;

  @FXML
  private void initialize() {
    portGeometry.setConverter(converter(value -> switch (value) {
      case RECTANGULAR -> Messages.get("port_geometry_rectangular");
      case CIRCULAR -> Messages.get("port_geometry_circular");
    }));
    portInletTermination.setConverter(converter(value -> switch (value) {
      case FLARED -> Messages.get("port_inlet_flared");
      case FLUSH -> Messages.get("port_inlet_flush");
      case FREE -> Messages.get("port_inlet_free");
      case WALL_ADJACENT -> Messages.get("port_inlet_wall_adjacent");
      case USER_DEFINED -> Messages.get("port_inlet_user_defined");
    }));
    portOutletTermination.setConverter(converter(value -> switch (value) {
      case FLARED -> Messages.get("port_outlet_flared");
      case FLUSH -> Messages.get("port_outlet_flush");
      case FREE -> Messages.get("port_outlet_free");
      case WALL_ADJACENT -> Messages.get("port_outlet_wall_adjacent");
      case USER_DEFINED -> Messages.get("port_outlet_user_defined");
    }));

    portGeometry.getItems().setAll(UpdatePortGeometryCommand.Type.RECTANGULAR, UpdatePortGeometryCommand.Type.CIRCULAR);

    portInletTermination.getItems().setAll(TerminationChoice.FLARED, TerminationChoice.FLUSH, TerminationChoice.FREE, TerminationChoice.WALL_ADJACENT, TerminationChoice.USER_DEFINED);

    portOutletTermination.getItems().setAll(TerminationChoice.FLARED, TerminationChoice.FLUSH, TerminationChoice.FREE, TerminationChoice.USER_DEFINED);

    portWidth.setUnitLabel(portWidthUnit);
    portLength.setUnitLabel(portLengthUnit);
    portArea.setUnitLabel(portAreaUnit);
    portVolume.setUnitLabel(portVolumeUnit);
    portHeight.setUnitLabel(portHeightUnit);
    portDiameter.setUnitLabel(portDiameterUnit);
    portInletFlaredRadius.setUnitLabel(portInletFlaredUnit);
    portOutletFlaredRadius.setUnitLabel(portOutletFlaredUnit);

    portWidth.setOnQuantityCommit(value -> commitPortWidth());
    portHeight.setOnQuantityCommit(value -> commitPortHeight());
    portDiameter.setOnQuantityCommit(value -> commitPortDiameter());
    portLength.setOnQuantityCommit(value -> commitPortLength());
    portInletFlaredRadius.setOnQuantityCommit(value -> commitPortInletFlaredRadius());
    portOutletFlaredRadius.setOnQuantityCommit(value -> commitPortOutletFlaredRadius());

    installListeners();
    java.util.function.Function<String, EndCorrectionCoefficient> parser = text ->
        text.isBlank() ? null : EndCorrectionCoefficient.of(formatter.parseValue(text).stripTrailingZeros().toPlainString());
    inletCorrectionCommit = new TextFieldCommit<>(
        portInletEndCorrection, parser, this::commitPortInletEndCorrection);
    outletCorrectionCommit = new TextFieldCommit<>(
        portOutletEndCorrection, parser, this::commitPortOutletEndCorrection);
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
    if (!isVented() || refreshing) {
      return;
    }

    portWidth.commit();
    portHeight.commit();
    portDiameter.commit();
    portLength.commit();

    inletCorrectionCommit.tryCommit();
    portInletFlaredRadius.commit();

    outletCorrectionCommit.tryCommit();
    portOutletFlaredRadius.commit();
  }

  private void installListeners() {
    portGeometry.valueProperty().addListener((observable, oldValue, newValue) -> {
      if (!refreshing) {
        commitPortGeometry(newValue);
      }
    });

    portInletTermination.valueProperty().addListener((observable, oldValue, newValue) -> {
      if (!refreshing) {
        commitPortInletTermination(newValue);
      }
    });

    portOutletTermination.valueProperty().addListener((observable, oldValue, newValue) -> {
      if (!refreshing) {
        commitPortOutletTermination(newValue);
      }
    });

    portInletTerminationWallCount.valueProperty().addListener((observable, oldValue, newValue) -> {
      if (!refreshing && newValue != null) {
        commitPortInletWallCount(newValue);
      }
    });







  }

  private void refresh() {
    refreshing = true;

    try {
      if (!isVented()) {
        clearControls();
        showPane(false);
        return;
      }

      showPane(true);

      var vented = (VentedEnclosure) design.loudspeaker().enclosure();

      var port = vented.port();

      switch (port.geometry()) {
        case CircularPortGeometry ignored -> showCircularPortControls(true);

        case RectangularPortGeometry ignored -> showCircularPortControls(false);
      }

      populate(port);
      showPortTerminationControls(port);

    } finally {
      refreshing = false;
      inletCorrectionCommit.synchronize();
      outletCorrectionCommit.synchronize();
    }
  }

  private void clear() {
    refreshing = true;

    try {
      clearControls();
      showPane(false);
    } finally {
      refreshing = false;
      inletCorrectionCommit.synchronize();
      outletCorrectionCommit.synchronize();
    }
  }

  private void clearControls() {
    portGeometry.setValue(null);

    portWidth.setQuantity(null);
    portHeight.setQuantity(null);
    portDiameter.setQuantity(null);
    portLength.setQuantity(null);
    portLength.setTooltip(null);
    portLength.getStyleClass().remove("validation-error");

    portArea.setQuantity(null);
    portVolume.setQuantity(null);

    portInletTermination.setValue(null);
    portInletEndCorrection.clear();
    portInletFlaredRadius.setQuantity(null);

    portInletTerminationWallCount.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 0, 0));

    portOutletTermination.setValue(null);
    portOutletEndCorrection.clear();
    portOutletFlaredRadius.setQuantity(null);

    showCircularPortControls(false);
    showInletWallCount(false);
    showInletFlareRadius(false);
    showOutletFlareRadius(false);
  }

  private void showPane(boolean visible) {
    portPane.setVisible(visible);
    portPane.setManaged(visible);
  }

  private void showCircularPortControls(boolean circular) {
    setVisible(portWidthLabel, !circular);
    setVisible(portWidth, !circular);
    setVisible(portWidthUnit, !circular);

    setVisible(portHeightLabel, !circular);
    setVisible(portHeight, !circular);
    setVisible(portHeightUnit, !circular);

    setVisible(portDiameterLabel, circular);
    setVisible(portDiameter, circular);
    setVisible(portDiameterUnit, circular);
  }

  private void showPortTerminationControls(Port port) {
    var inlet = port.inlet();
    var outlet = port.outlet();

    showInletWallCount(inlet instanceof WallAdjacentTermination);
    showInletFlareRadius(inlet instanceof FlaredTermination);
    showOutletFlareRadius(outlet instanceof FlaredTermination);

    /*
     * Current model:
     *
     * User defined is obviously editable.
     *
     * Flared / wall-adjacent currently also carry an
     * explicit end-correction value, so leave them
     * editable until the end-correction calculator
     * replaces that behaviour.
     */
    portInletEndCorrection.setEditable(
        inlet instanceof UserDefinedTermination || inlet instanceof FlaredTermination || inlet instanceof WallAdjacentTermination);

    portOutletEndCorrection.setEditable(outlet instanceof UserDefinedTermination || outlet instanceof FlaredTermination);
  }

  private void showInletWallCount(boolean visible) {
    setVisible(portInletTerminationWallCountLabel, visible);
    setVisible(portInletTerminationWallCount, visible);
  }

  private void showInletFlareRadius(boolean visible) {
    setVisible(portInletFlaredRadiusLabel, visible);
    setVisible(portInletFlaredRadius, visible);
    setVisible(portInletFlaredUnit, visible);
  }

  private void showOutletFlareRadius(boolean visible) {
    setVisible(portOutletFlaredRadiusLabel, visible);
    setVisible(portOutletFlaredRadius, visible);
    setVisible(portOutletFlaredUnit, visible);
  }

  private void setVisible(javafx.scene.Node node, boolean visible) {
    node.setVisible(visible);
    node.setManaged(visible);
  }

  /*
   * Model -> UI
   */

  private void populate(Port port) {
    switch (port.geometry()) {
      case RectangularPortGeometry rectangular -> {
        portGeometry.setValue(UpdatePortGeometryCommand.Type.RECTANGULAR);
        portWidth.setQuantity(rectangular.width().optional().orElse(null));
        portHeight.setQuantity(rectangular.height().optional().orElse(null));
      }

      case CircularPortGeometry circular -> {
        portGeometry.setValue(UpdatePortGeometryCommand.Type.CIRCULAR);
        portDiameter.setQuantity(circular.diameter().optional().orElse(null));
      }
    }

    portLength.setQuantity(port.length().optional().orElse(null));
    var impossibleLength = port.length().optional()
        .filter(value -> !CalculationInputs.positive(value.metres())).isPresent();
    if (impossibleLength) {
      var message = port.length() instanceof CalculatedValue<?>
          ? Messages.get("validation_unrealizable_port")
          : Messages.get("validation_port_length_positive");
      portLength.setTooltip(new Tooltip(message));
      if (!portLength.getStyleClass().contains("validation-error")) {
        portLength.getStyleClass().add("validation-error");
      }
    } else {
      portLength.setTooltip(null);
      portLength.getStyleClass().remove("validation-error");
    }
    portArea.setQuantity(calculatePortArea(port).orElse(null));
    portVolume.setQuantity(calculatePortVolume(port).orElse(null));

    populateInletTermination(port.inlet());
    populateOutletTermination(port.outlet());
  }

  private void populateInletTermination(PortInletTermination inlet) {
    switch (inlet) {
      case FlaredTermination flared -> {
        portInletTermination.setValue(TerminationChoice.FLARED);
        portInletFlaredRadius.setQuantity(flared.flareRadius().optional().orElse(null));
      }
      case FlushTermination ignored -> portInletTermination.setValue(TerminationChoice.FLUSH);
      case FreeTermination ignored -> portInletTermination.setValue(TerminationChoice.FREE);
      case UserDefinedTermination ignored -> portInletTermination.setValue(TerminationChoice.USER_DEFINED);
      case WallAdjacentTermination wallAdjacent -> {
        portInletTermination.setValue(TerminationChoice.WALL_ADJACENT);
        portInletTerminationWallCount.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 3, wallAdjacent.wallCount()));
      }
    }

    if (!(inlet instanceof WallAdjacentTermination)) {
      portInletTerminationWallCount.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 0, 0));
    }

    setNumericValue(portInletEndCorrection, Optional.of(inlet.endCorrectionCoefficient()), EndCorrectionCoefficient::value, 3);
  }

  private void populateOutletTermination(PortOutletTermination outlet) {
    switch (outlet) {
      case FlaredTermination flared -> {
        portOutletTermination.setValue(TerminationChoice.FLARED);
        portOutletFlaredRadius.setQuantity(flared.flareRadius().optional().orElse(null));
      }
      case FlushTermination ignored -> portOutletTermination.setValue(TerminationChoice.FLUSH);
      case FreeTermination ignored -> portOutletTermination.setValue(TerminationChoice.FREE);
      case UserDefinedTermination ignored -> portOutletTermination.setValue(TerminationChoice.USER_DEFINED);
    }

    setNumericValue(portOutletEndCorrection, Optional.of(outlet.endCorrectionCoefficient()), EndCorrectionCoefficient::value, 3);
  }

  /*
   * UI -> Model
   */

  private void commitPortGeometry(UpdatePortGeometryCommand.Type value) {
    if (!isVented() || value == null) {
      return;
    }

    var current = ((VentedEnclosure) design.loudspeaker().enclosure()).port().geometry();
    var remembered = rememberedGeometries.computeIfAbsent(
        design.id(), ignored -> new EnumMap<>(UpdatePortGeometryCommand.Type.class));
    var currentType = current instanceof CircularPortGeometry
        ? UpdatePortGeometryCommand.Type.CIRCULAR
        : UpdatePortGeometryCommand.Type.RECTANGULAR;
    remembered.put(currentType, current);
    designActions.execute(new UpdatePortGeometryCommand(
        design.id(), value, Optional.ofNullable(remembered.get(value))));
  }

  private void commitPortWidth() {
    if (!isVented()) {
      return;
    }

    var parameter = fetchLength(portWidth);
    designActions.execute(new UpdatePortWidthCommand(design.id(), parameter));

  }

  private void commitPortHeight() {
    if (!isVented()) {
      return;
    }

    var parameter = fetchLength(portHeight);
    designActions.execute(new UpdatePortHeightCommand(design.id(), parameter));

  }

  private void commitPortDiameter() {
    if (!isVented()) {
      return;
    }

    var parameter = fetchLength(portDiameter);
    designActions.execute(new UpdatePortDiameterCommand(design.id(), parameter));

  }

  private void commitPortLength() {
    if (!isVented()) {
      return;
    }

    var parameter = fetchLength(portLength);
    designActions.execute(new UpdatePortLengthCommand(design.id(), parameter));

  }

  private void commitPortInletTermination(TerminationChoice value) {
    if (!isVented() || value == null) {
      return;
    }

    var inlet = createInletTermination(value);
    designActions.execute(new UpdatePortInletTerminationCommand(design.id(), inlet));
  }

  private void commitPortOutletTermination(TerminationChoice value) {
    if (!isVented() || value == null) {
      return;
    }

    var outlet = createOutletTermination(value);
    designActions.execute(new UpdatePortOutletTerminationCommand(design.id(), outlet));
  }

  private void commitPortInletEndCorrection(EndCorrectionCoefficient coefficient) {
    if (!isVented() || designActions == null || coefficient == null) return;
    designActions.execute(new UpdatePortInletEndCorrectionCommand(design.id(), coefficient));
  }

  private void commitPortOutletEndCorrection(EndCorrectionCoefficient coefficient) {
    if (!isVented() || designActions == null || coefficient == null) return;
    designActions.execute(new UpdatePortOutletEndCorrectionCommand(design.id(), coefficient));
  }

  private void commitPortInletFlaredRadius() {
    if (!isVented()) {
      return;
    }

    var radius = fetchLength(portInletFlaredRadius);

    designActions.execute(new UpdatePortInletFlareRadiusCommand(design.id(), radius));

    /*
     * Once flare radius is used to calculate end
     * correction, that calculation belongs here.
     */

  }

  private void commitPortOutletFlaredRadius() {
    if (!isVented()) {
      return;
    }

    var radius = fetchLength(portOutletFlaredRadius);

    designActions.execute(new UpdatePortOutletFlareRadiusCommand(design.id(), radius));


  }

  private void commitPortInletWallCount(int wallCount) {
    if (!isVented()) {
      return;
    }

    designActions.execute(new UpdatePortInletWallCountCommand(design.id(), wallCount));

    /*
     * Same principle as flare radius:
     * once wall count calculates end correction,
     * recalculate it here before tuning.
     */

  }

  private PortInletTermination createInletTermination(TerminationChoice value) {
    return switch (value) {
      case FLARED -> new FlaredTermination(supplied(Length.millimetres("20")), EndCorrectionCoefficients.FREE);
      case FLUSH -> new FlushTermination();
      case FREE -> new FreeTermination();
      case WALL_ADJACENT -> new WallAdjacentTermination(3, EndCorrectionCoefficients.FREE);
      case USER_DEFINED -> new UserDefinedTermination(EndCorrectionCoefficients.DEFAULT);
      default -> throw new IllegalStateException("Unexpected inlet termination: " + value);
    };
  }

  private PortOutletTermination createOutletTermination(TerminationChoice value) {
    return switch (value) {
      case FLARED -> new FlaredTermination(supplied(Length.millimetres("20")), EndCorrectionCoefficients.FREE);
      case FLUSH -> new FlushTermination();
      case FREE -> new FreeTermination();
      case USER_DEFINED -> new UserDefinedTermination(EndCorrectionCoefficients.DEFAULT);
      default -> throw new IllegalStateException("Unexpected outlet termination: " + value);
    };
  }

  private PortInletTermination withEndCorrection(PortInletTermination termination, EndCorrectionCoefficient correction) {
    return switch (termination) {
      case FlaredTermination flared -> new FlaredTermination(flared.flareRadius(), correction);
      case FlushTermination flush -> flush;
      case FreeTermination free -> free;
      case WallAdjacentTermination wallAdjacent -> new WallAdjacentTermination(wallAdjacent.wallCount(), correction);
      case UserDefinedTermination ignored -> new UserDefinedTermination(correction);
    };
  }

  private PortOutletTermination withEndCorrection(PortOutletTermination termination, EndCorrectionCoefficient correction) {
    return switch (termination) {
      case FlaredTermination flared -> new FlaredTermination(flared.flareRadius(), correction);
      case FlushTermination flush -> flush;
      case FreeTermination free -> free;
      case UserDefinedTermination ignored -> new UserDefinedTermination(correction);
    };
  }

  /*
   * Input / formatting
   */

  private ParameterValue<Length> fetchLength(QuantityField<Length> field) {
    return field.getQuantity() == null ? missing() : supplied(field.getQuantity());
  }

  private ParameterValue<EndCorrectionCoefficient> fetchEndCorrection(TextField field) {

    return fetchParameterValue(field, text -> EndCorrectionCoefficient.of(formatter.parseValue(text).stripTrailingZeros().toPlainString()));
  }

  private <T> ParameterValue<T> fetchParameterValue(TextField field, Function<String, T> transform) {
    var text = field.getText();

    return text == null || text.isBlank() ? missing() : supplied(transform.apply(text.trim()));
  }

  private <T> void setParameterValue(TextField field, ParameterValue<T> value, Function<T, Value> transform) {
    setValue(field, value.optional(), transform);
  }

  private <T> void setValue(TextField field, Optional<T> value, Function<T, Value> transform) {
    field.setText(value.map(transform).map(formatter::formatValue).orElse(""));
  }

  private <T> void setNumericValue(TextField field, ParameterValue<T> value, Function<T, Value> transform, int fractionDigits) {
    setNumericValue(field, value.optional(), transform, fractionDigits);
  }

  private <T> void setNumericValue(TextField field, Optional<T> value, Function<T, Value> transform, int fractionDigits) {
    field.setText(value.map(transform).map(v -> formatter.formatNumericValue(v, fractionDigits)).orElse(""));
  }


  /*
   * Derived UI values
   */

  private Optional<Area> calculatePortArea(Port port) {
    return switch (port.geometry()) {
      case RectangularPortGeometry rectangular ->
          rectangular.width().optional().flatMap(width -> rectangular.height().optional().map(height -> Area.rectangle(width, height)));

      case CircularPortGeometry circular -> circular.diameter().optional().map(Area::circle);
    };
  }

  private Optional<Volume> calculatePortVolume(Port port) {
    return calculatePortArea(port).flatMap(area -> port.length().optional().map(length -> Volume.of(area, length)));
  }

  private boolean isVented() {
    return design != null && design.loudspeaker().enclosure() instanceof VentedEnclosure;
  }
  private static <T> StringConverter<T> converter(Function<T, String> display) {
    return new StringConverter<>() {
      @Override public String toString(T value) {
        return value == null ? "" : display.apply(value);
      }
      @Override public T fromString(String text) {
        throw new UnsupportedOperationException("Select an item instead of entering text");
      }
    };
  }

}
