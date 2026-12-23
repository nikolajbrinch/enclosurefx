package org.enclosurefx.ui.design;

import static org.enclosurefx.domain.parameter.Parameters.missing;

import java.util.function.Function;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import org.enclosurefx.physics.formulas.AcousticConstants;
import org.enclosurefx.physics.vented.calculations.PortCalculator;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.DecimalMath;
import javafx.util.StringConverter;
import org.enclosurefx.ui.i18n.Messages;

import org.enclosurefx.application.command.ChangeEnclosureTypeCommand;
import org.enclosurefx.application.command.UpdateTuningCommand;
import org.enclosurefx.application.command.UpdateEnclosureVolumeCommand;
import org.enclosurefx.domain.enclosure.Enclosure;
import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import java.util.Optional;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.ui.ValueFormatter;
import org.enclosurefx.ui.actions.DesignActions;
import org.enclosurefx.ui.units.QuantityField;
import org.enclosurefx.ui.units.TextFieldCommit;

public final class EnclosurePaneController {

  private final ValueFormatter formatter =
      new ValueFormatter();

  private final PortCalculator portCalculator = new PortCalculator();
  private final BigDecimalEvaluator evaluator = new BigDecimalEvaluator(DecimalMath.MC);

  @FXML
  private ComboBox<ChangeEnclosureTypeCommand.Type> enclosureType;

  @FXML
  private QuantityField<Volume> volumeField;

  @FXML
  private Label volumeUnit;

  @FXML
  private Label tuningLabel;

  @FXML
  private TextField tuningField;

  @FXML
  private Label tuningUnit;

  private LoudspeakerDesign design;
  private DesignActions designActions;

  // Editing convenience only: preserve inactive configurations per design.
  private final Map<LoudspeakerDesignId, EnumMap<ChangeEnclosureTypeCommand.Type, Enclosure>>
      rememberedEnclosures = new HashMap<>();

  private boolean refreshing;
  private TextFieldCommit<Frequency> tuningCommit;

  @FXML
  private void initialize() {
    enclosureType.setConverter(new StringConverter<>() {
      @Override
      public String toString(ChangeEnclosureTypeCommand.Type value) {
        if (value == null) return "";
        return switch (value) {
          case SEALED -> Messages.get("enclosure_sealed");
          case VENTED -> Messages.get("enclosure_vented");
        };
      }

      @Override
      public ChangeEnclosureTypeCommand.Type fromString(String text) {
        throw new UnsupportedOperationException("Enclosure type is selected, not entered");
      }
    });
    enclosureType.getItems()
        .setAll(
            ChangeEnclosureTypeCommand.Type.VENTED,
            ChangeEnclosureTypeCommand.Type.SEALED
        );

    enclosureType.valueProperty()
        .addListener(
            (observable, oldValue, newValue) -> {
              if (!refreshing) {
                commitEnclosureType(newValue);
              }
            }
        );

    volumeField.setUnitLabel(volumeUnit);
    volumeField.setOnQuantityCommit(value -> commitVolume());

    tuningCommit = new TextFieldCommit<>(tuningField,
        text -> text.isBlank() ? null : Frequency.hertz(formatter.parseValue(text).stripTrailingZeros().toPlainString()),
        value -> commitTuning(value));

    clear();
  }

  public void setDesign(LoudspeakerDesign design) {
    this.design = design;
    refresh();
  }

  public void setDesignActions(
      DesignActions designActions
  ) {
    this.designActions = designActions;
  }

  public void commitPendingEdits() {
    if (design == null || refreshing) {
      return;
    }

    volumeField.commit();
    tuningCommit.tryCommit();
  }

  /*
   * Model -> UI
   */

  private void refresh() {
    refreshing = true;

    try {
      var enabled = design != null;

      enclosureType.setDisable(!enabled);
      volumeField.setDisable(!enabled);

      if (!enabled) {
        clearControls();
        return;
      }

      var enclosure =
          design.loudspeaker().enclosure();

      switch (enclosure) {
        case SealedEnclosure sealed -> {
          enclosureType.setValue(ChangeEnclosureTypeCommand.Type.SEALED);

          showTuning(false);
          markTuningError(null);

          setVolume(
              sealed.netVolume()
          );
        }

        case VentedEnclosure vented -> {
          enclosureType.setValue(ChangeEnclosureTypeCommand.Type.VENTED);

          showTuning(true);

          setVolume(
              vented.netVolume()
          );

          setNumericValue(
              tuningField,
              vented.tuning(),
              Frequency::hertz,
              1
          );
          updateTuningValidation(vented);
        }
      }

    } finally {
      refreshing = false;
      tuningCommit.synchronize();
    }
  }

  private void clear() {
    refreshing = true;

    try {
      enclosureType.setDisable(true);
      volumeField.setDisable(true);

      clearControls();

    } finally {
      refreshing = false;
      tuningCommit.synchronize();
    }
  }

  /** Distinguish an unavailable tuning from a physically unrealizable port. */
  private void updateTuningValidation(VentedEnclosure enclosure) {
    var volume = enclosure.netVolume().optional();
    var tuning = enclosure.tuning().optional();

    if (volume.isEmpty() || tuning.isEmpty()) {
      markTuningError(null);
      return;
    }
    if (evaluator.apply(volume.orElseThrow().cubicMetres()).signum() <= 0
        || evaluator.apply(tuning.orElseThrow().hertz()).signum() <= 0) {
      markTuningError(Messages.get("validation_positive_enclosure_dimensions"));
      return;
    }

    var physicalLength = portCalculator.requiredPhysicalLength(enclosure.port(),
        volume.orElseThrow(), tuning.orElseThrow(),
        AcousticConstants.SPEED_OF_SOUND);
    if (physicalLength.isEmpty()
        || evaluator.apply(physicalLength.orElseThrow().metres()).signum() <= 0) {
      markTuningError(Messages.get("validation_unrealizable_port"));
      return;
    }
    markTuningError(null);
  }

  private void markTuningError(String message) {
    tuningField.setTooltip(message == null ? null : new Tooltip(message));
    tuningField.setStyle(message == null ? "" : "-fx-border-color: firebrick; -fx-border-width: 1.5;");
  }

  private void clearControls() {
    enclosureType.setValue(null);

    volumeField.setQuantity(null);
    tuningField.clear();
    markTuningError(null);

    showTuning(false);
  }

  private void setVolume(
      ParameterValue<Volume> volume
  ) {
    volumeField.setQuantity(volume.optional().orElse(null));
  }

  private void showTuning(boolean visible) {
    setVisible(tuningLabel, visible);
    setVisible(tuningField, visible);
    setVisible(tuningUnit, visible);
  }

  private void setVisible(
      Node node,
      boolean visible
  ) {
    node.setVisible(visible);
    node.setManaged(visible);
  }

  /*
   * UI -> Model
   */

  private void commitEnclosureType(
      ChangeEnclosureTypeCommand.Type value
  ) {
    if (design == null || value == null) {
      return;
    }

    if (designActions != null) {
      var current = design.loudspeaker().enclosure();
      var currentType = current instanceof SealedEnclosure
          ? ChangeEnclosureTypeCommand.Type.SEALED
          : ChangeEnclosureTypeCommand.Type.VENTED;
      var remembered = rememberedEnclosures.computeIfAbsent(
          design.id(), ignored -> new EnumMap<>(ChangeEnclosureTypeCommand.Type.class));
      remembered.put(currentType, current);
      designActions.execute(new ChangeEnclosureTypeCommand(
          design.id(), value, Optional.ofNullable(remembered.get(value))));
    }
  }

  private void commitVolume() {
    if (design == null) {
      return;
    }

    ParameterValue<Volume> parameter = volumeField.getQuantity() == null
        ? missing() : org.enclosurefx.domain.parameter.Parameters.supplied(volumeField.getQuantity());

    if (designActions != null) {
      designActions.execute(new UpdateEnclosureVolumeCommand(design.id(), parameter));
    }
  }

  private void commitTuning(Frequency value) {
    if (!isVented() || designActions == null) return;
    ParameterValue<Frequency> parameter = value == null ? missing()
        : org.enclosurefx.domain.parameter.Parameters.supplied(value);
    designActions.execute(new UpdateTuningCommand(design.id(), parameter));
  }

  /*
   * Input / formatting
   */

  private <T> ParameterValue<T> fetchParameterValue(
      TextField field,
      Function<String, T> transform
  ) {
    var text =
        field.getText();

    return text == null || text.isBlank()
        ? missing()
        : org.enclosurefx.domain.parameter.Parameters.supplied(
            transform.apply(
                text.trim()
            )
        );
  }

  private <T> void setParameterValue(
      TextField field,
      ParameterValue<T> value,
      Function<T, org.enclosurefx.math.Value> transform
  ) {
    field.setText(
        value.optional()
            .map(transform)
            .map(formatter::formatValue)
            .orElse("")
    );
  }

  private <T> void setNumericValue(
      TextField field,
      ParameterValue<T> value,
      Function<T, org.enclosurefx.math.Value> transform,
      int fractionDigits
  ) {
    field.setText(
        value.optional()
            .map(transform)
            .map(v ->
                formatter.formatNumericValue(
                    v,
                    fractionDigits
                )
            )
            .orElse("")
    );
  }


  private boolean isVented() {
    return design != null
        && design.loudspeaker().enclosure()
        instanceof VentedEnclosure;
  }
}
