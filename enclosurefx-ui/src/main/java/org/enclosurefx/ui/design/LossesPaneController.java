package org.enclosurefx.ui.design;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;

import java.util.function.Function;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.util.StringConverter;
import org.enclosurefx.ui.i18n.Messages;
import org.enclosurefx.physics.calculations.PhysicalInputValidation;
import org.enclosurefx.application.command.UpdateQaCommand;
import org.enclosurefx.application.command.UpdateQbCommand;
import org.enclosurefx.application.command.UpdateEnclosureLossModeCommand;
import org.enclosurefx.domain.enclosure.EnclosureLossMode;
import org.enclosurefx.domain.enclosure.QaLosses;
import org.enclosurefx.domain.enclosure.QlLosses;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.port.QpLosses;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.ui.ValueFormatter;
import org.enclosurefx.ui.units.TextFieldCommit;
import org.enclosurefx.ui.actions.DesignActions;
import org.enclosurefx.application.command.UpdateQlCommand;
import org.enclosurefx.application.command.UpdateQpCommand;

public final class LossesPaneController {

  private final ValueFormatter formatter = new ValueFormatter();

  @FXML
  private ComboBox<EnclosureLossMode> lossModeSelector;

  @FXML
  private Label qbLabel;

  @FXML
  private Label qbHint;

  @FXML
  private Label derivedQbLabel;

  @FXML
  private Label derivedQbValue;

  @FXML
  private TextField qbField;

  @FXML
  private Label qaLabel;

  @FXML
  private Label qlLabel;

  @FXML
  private ComboBox<QaLosses> qaSelector;

  @FXML
  private TextField qaField;

  @FXML
  private ComboBox<QlLosses> qlSelector;

  @FXML
  private TextField qlField;

  @FXML
  private Label qpLabel;

  @FXML
  private ComboBox<QpLosses> qpSelector;

  @FXML
  private TextField qpField;

  private LoudspeakerDesign design;
  private DesignActions designActions;

  private boolean refreshing;
  private TextFieldCommit<QFactor> qbCommit;
  private TextFieldCommit<QFactor> qaCommit;
  private TextFieldCommit<QFactor> qlCommit;
  private TextFieldCommit<QFactor> qpCommit;

  @FXML
  private void initialize() {
    lossModeSelector.setConverter(converter(mode -> switch (mode) {
      case DETAILED -> Messages.get("losses_model_detailed");
      case COMBINED -> Messages.get("losses_model_combined");
    }));
    lossModeSelector.getItems().setAll(EnclosureLossMode.values());
    derivedQbLabel.setTooltip(new Tooltip(Messages.get("losses_equivalent_qb_help")));
    derivedQbValue.setTooltip(new Tooltip(Messages.get("losses_equivalent_qb_help")));
    qbLabel.setTooltip(new Tooltip(Messages.get("losses_qb_help")));
    qbField.setTooltip(new Tooltip(Messages.get("losses_qb_help")));
    lossModeSelector.valueProperty().addListener((observable, oldValue, newValue) -> {
      if (!refreshing && design != null && designActions != null && newValue != null) {
        designActions.execute(new UpdateEnclosureLossModeCommand(design.id(), newValue));
      }
    });

    qaSelector.setConverter(converter(value -> switch (value) {
      case NO_FILL -> Messages.get("losses_qa_no_fill");
      case LIGHT_FILL -> Messages.get("losses_qa_light_fill");
      case WALL_LINING -> Messages.get("losses_qa_wall_lining");
      case HEAVY_FILL -> Messages.get("losses_qa_heavy_fill");
      case USER_DEFINED -> Messages.get("losses_qa_user_defined");
    }));
    qlSelector.setConverter(converter(value -> switch (value) {
      case VERY_TIGHT -> Messages.get("losses_ql_very_tight");
      case TIGHT -> Messages.get("losses_ql_tight");
      case TYPICAL -> Messages.get("losses_ql_typical");
      case DEFAULT -> Messages.get("losses_ql_default");
      case USER_DEFINED -> Messages.get("losses_ql_user_defined");
    }));
    qpSelector.setConverter(converter(value -> switch (value) {
      case LOW_LOSS -> Messages.get("losses_qp_low_loss");
      case GOOD -> Messages.get("losses_qp_good");
      case TYPICAL -> Messages.get("losses_qp_typical");
      case RESTRICTED -> Messages.get("losses_qp_restricted");
      case USER_DEFINED -> Messages.get("losses_qp_user_defined");
    }));

    qaSelector.getItems().setAll(QaLosses.values());

    qlSelector.getItems().setAll(QlLosses.values());

    qpSelector.getItems().setAll(QpLosses.values());

    qaSelector.valueProperty().addListener((observable, oldValue, newValue) -> {
      if (!refreshing && newValue != null) {
        commitQaSelection(newValue);
      }
    });

    qlSelector.valueProperty().addListener((observable, oldValue, newValue) -> {
      if (!refreshing && newValue != null) {
        commitQlSelection(newValue);
      }
    });

    qpSelector.valueProperty().addListener((observable, oldValue, newValue) -> {
      if (!refreshing && newValue != null) {
        commitQpSelection(newValue);
      }
    });

    java.util.function.Function<String, QFactor> parser = text ->
        text.isBlank() ? null : QFactor.of(formatter.parseValue(text).stripTrailingZeros().toPlainString());
    qbCommit = new TextFieldCommit<>(qbField, text -> {
      if (text.isBlank()) return null;
      var value = formatter.parseValue(text);
      if (value.signum() <= 0) throw new IllegalArgumentException("Qb must be positive");
      return QFactor.of(value.stripTrailingZeros().toPlainString());
    }, this::commitQb);
    qaCommit = new TextFieldCommit<>(qaField, parser, this::commitQa);
    qlCommit = new TextFieldCommit<>(qlField, parser, this::commitQl);
    qpCommit = new TextFieldCommit<>(qpField, parser, this::commitQp);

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

    qbCommit.tryCommit();
    qaCommit.tryCommit();
    qlCommit.tryCommit();
    qpCommit.tryCommit();
  }

  private void refresh() {
    refreshing = true;

    try {
      var enabled = design != null;

      lossModeSelector.setDisable(!enabled);
      qbField.setDisable(!enabled);
      qaSelector.setDisable(!enabled);
      qaField.setDisable(!enabled);
      qlSelector.setDisable(!enabled);
      qlField.setDisable(!enabled);

      if (!enabled) {
        clearControls();
        showCombined(false, false);
        showDetailed(false);
        showQp(false);
        return;
      }

      var enclosure = design.loudspeaker().enclosure();
      var lossMode = enclosure.losses().mode();
      lossModeSelector.setValue(lossMode);
      setParameterValue(qbField, enclosure.losses().qb(), QFactor::value, formatter::formatNumericValue);
      showCombined(lossMode == EnclosureLossMode.COMBINED,
          enclosure.losses().qb().optional().isEmpty());
      showDetailed(lossMode == EnclosureLossMode.DETAILED);
      var detailedQp = enclosure instanceof VentedEnclosure vented
          ? vented.qp() : org.enclosurefx.domain.parameter.Parameters.<QFactor>missing();
      try {
        derivedQbValue.setText(enclosure.losses().detailedEquivalentQb(detailedQp)
            .map(q -> formatter.formatNumericValue(q.value())).orElse("∞"));
      } catch (ArithmeticException | IllegalArgumentException invalidLoss) {
        derivedQbValue.setText(Messages.get("losses_qb_invalid"));
      }

      setParameterValue(qaField, enclosure.losses().qa(), QFactor::value);

      qaSelector.setValue(enclosure.losses().qa().optional()
          .map(QaLosses::fromQFactor).orElse(null));

      setParameterValue(qlField, enclosure.losses().ql(), QFactor::value);

      qlSelector.setValue(enclosure.losses().ql().optional()
          .map(QlLosses::fromQFactor).orElse(null));

      if (enclosure instanceof VentedEnclosure vented) {
        showQp(lossMode == EnclosureLossMode.DETAILED);

        setParameterValue(qpField, vented.qp(), QFactor::value);

        qpSelector.setValue(vented.qp().optional()
            .map(QpLosses::fromQFactor).orElse(null));
      } else {
        showQp(false);
        qpSelector.setValue(null);
        qpField.clear();
      }

      markPositive(qbField, lossMode == EnclosureLossMode.COMBINED
          && PhysicalInputValidation.nonPositive(enclosure.losses().qb(), QFactor::value));
      markPositive(qaField, lossMode == EnclosureLossMode.DETAILED
          && PhysicalInputValidation.nonPositive(enclosure.losses().qa(), QFactor::value));
      markPositive(qlField, lossMode == EnclosureLossMode.DETAILED
          && PhysicalInputValidation.nonPositive(enclosure.losses().ql(), QFactor::value));
      markPositive(qpField, lossMode == EnclosureLossMode.DETAILED
          && enclosure instanceof VentedEnclosure vented
          && PhysicalInputValidation.nonPositive(vented.qp(), QFactor::value));

    } finally {
      refreshing = false;
      qbCommit.synchronize();
      qaCommit.synchronize();
      qlCommit.synchronize();
      qpCommit.synchronize();
    }
  }

  private void clear() {
    refreshing = true;

    try {
      clearControls();

      lossModeSelector.setDisable(true);
      qbField.setDisable(true);
      qaSelector.setDisable(true);
      qaField.setDisable(true);
      qlSelector.setDisable(true);
      qlField.setDisable(true);

      showQp(false);
      showCombined(false, false);
      showDetailed(false);
    } finally {
      refreshing = false;
      qbCommit.synchronize();
      qaCommit.synchronize();
      qlCommit.synchronize();
      qpCommit.synchronize();
    }
  }

  private void clearControls() {
    lossModeSelector.setValue(null);
    qbField.clear();
    derivedQbValue.setText("");
    qaSelector.setValue(null);
    qaField.clear();

    qlSelector.setValue(null);
    qlField.clear();

    qpSelector.setValue(null);
    qpField.clear();
    markPositive(qbField, false);
    markPositive(qaField, false);
    markPositive(qlField, false);
    markPositive(qpField, false);
  }

  /** Invalid values are highlighted only when their loss model is active. */
  private void markPositive(TextField field, boolean invalid) {
    field.getStyleClass().remove("validation-error");
    if (invalid) {
      field.getStyleClass().add("validation-error");
      field.setTooltip(new Tooltip(Messages.get("validation_positive_loss_parameter")));
    } else {
      field.setTooltip(field == qbField
          ? new Tooltip(Messages.get("losses_qb_help")) : null);
    }
  }

  private void showCombined(boolean visible, boolean missingQb) {
    qbLabel.setVisible(visible);
    qbLabel.setManaged(visible);
    qbField.setVisible(visible);
    qbField.setManaged(visible);
    qbField.setDisable(!visible || design == null);
    qbHint.setVisible(visible && missingQb);
    qbHint.setManaged(visible && missingQb);
  }

  private void showDetailed(boolean visible) {
    qaSelector.setDisable(!visible || design == null);
    qaField.setDisable(!visible || design == null);
    qlSelector.setDisable(!visible || design == null);
    qlField.setDisable(!visible || design == null);
    derivedQbLabel.setVisible(visible);
    derivedQbLabel.setManaged(visible);
    derivedQbValue.setVisible(visible);
    derivedQbValue.setManaged(visible);
    qaLabel.setVisible(visible);
    qaLabel.setManaged(visible);
    qaSelector.setVisible(visible);
    qaSelector.setManaged(visible);
    qaField.setVisible(visible);
    qaField.setManaged(visible);
    qlLabel.setVisible(visible);
    qlLabel.setManaged(visible);
    qlSelector.setVisible(visible);
    qlSelector.setManaged(visible);
    qlField.setVisible(visible);
    qlField.setManaged(visible);
  }

  private void showQp(boolean visible) {
    qpSelector.setDisable(!visible || design == null);
    qpField.setDisable(!visible || design == null);
    qpLabel.setVisible(visible);
    qpLabel.setManaged(visible);

    qpSelector.setVisible(visible);
    qpSelector.setManaged(visible);

    qpField.setVisible(visible);
    qpField.setManaged(visible);
  }

  private void commitQaSelection(QaLosses value) {
    if (design == null) {
      return;
    }

    var qFactor = switch (value) {
      case NO_FILL -> QaLosses.NO_FILL.qFactor();

      case LIGHT_FILL -> QaLosses.LIGHT_FILL.qFactor();

      case WALL_LINING -> QaLosses.WALL_LINING.qFactor();

      case HEAVY_FILL -> QaLosses.HEAVY_FILL.qFactor();

      case USER_DEFINED -> parseQFactor(qaField);

      default -> throw new IllegalStateException("Unexpected value: " + value);
    };

    updateEnclosureQa(qFactor);
  }

  private void commitQb(QFactor value) {
    if (design == null || designActions == null) return;
    ParameterValue<QFactor> parameter = value == null ? missing() : supplied(value);
    designActions.execute(new UpdateQbCommand(design.id(), parameter));
  }

  private void commitQa(QFactor value) {
    if (design == null || designActions == null) return;
    ParameterValue<QFactor> parameter = value == null ? missing() : supplied(value);
    designActions.execute(new UpdateQaCommand(design.id(), parameter));
  }

  private void commitQlSelection(QlLosses value) {
    if (design == null) {
      return;
    }

    var qFactor = switch (value) {
      case TIGHT -> QlLosses.TIGHT.qFactor();

      case VERY_TIGHT -> QlLosses.VERY_TIGHT.qFactor();

      case TYPICAL -> QlLosses.TYPICAL.qFactor();

      case DEFAULT -> QlLosses.DEFAULT.qFactor();

      case USER_DEFINED -> parseQFactor(qlField);

      default -> throw new IllegalStateException("Unexpected value: " + value);
    };

    designActions.execute(new UpdateQlCommand(design.id(), supplied(qFactor)));
  }

  private void commitQl(QFactor value) {
    if (design == null || designActions == null) return;
    ParameterValue<QFactor> parameter = value == null ? missing() : supplied(value);
    designActions.execute(new UpdateQlCommand(design.id(), parameter));
  }

  private void commitQpSelection(QpLosses value) {
    if (!isVented()) {
      return;
    }

    var qFactor = switch (value) {
      case LOW_LOSS -> QpLosses.LOW_LOSS.qFactor();

      case GOOD -> QpLosses.GOOD.qFactor();

      case RESTRICTED -> QpLosses.RESTRICTED.qFactor();

      case TYPICAL -> QpLosses.TYPICAL.qFactor();

      case USER_DEFINED -> parseQFactor(qpField);

      default -> throw new IllegalStateException("Unexpected value: " + value);
    };

    designActions.execute(new UpdateQpCommand(design.id(), supplied(qFactor)));
  }

  private void commitQp(QFactor value) {
    if (!isVented() || designActions == null) return;
    ParameterValue<QFactor> parameter = value == null ? missing() : supplied(value);
    designActions.execute(new UpdateQpCommand(design.id(), parameter));
  }

  private void updateEnclosureQa(QFactor qFactor) {
    if (design != null && designActions != null) {
      designActions.execute(new UpdateQaCommand(design.id(), supplied(qFactor)));
    }
  }

  private QFactor parseQFactor(TextField field) {
    return QFactor.of(formatter.parseValue(field.getText()).toPlainString());
  }


  private <T> ParameterValue<T> fetchParameterValue(TextField field, Function<String, T> transform) {
    var text = field.getText();

    return text == null || text.isBlank() ? missing() : supplied(transform.apply(text.trim()));
  }

  private <T> void setParameterValue(TextField field, ParameterValue<T> value, Function<T, org.enclosurefx.math.Value> transform) {
    setParameterValue(field, value, transform, formatter::formatValue);
  }

  private <T> void setParameterValue(TextField field, ParameterValue<T> value,
      Function<T, org.enclosurefx.math.Value> transform, Function<org.enclosurefx.math.Value, String> format) {
    field.setText(value.optional().map(transform).map(format).orElse(""));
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
