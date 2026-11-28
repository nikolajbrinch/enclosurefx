package org.enclosurefx.ui.design;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;

import java.util.function.Function;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;

import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.signal.Signal;
import org.enclosurefx.ui.ValueFormatter;
import org.enclosurefx.ui.units.TextFieldCommit;
import org.enclosurefx.ui.actions.DesignActions;
import org.enclosurefx.application.command.UpdateSignalCommand;

public final class SignalPaneController {

  private final ValueFormatter formatter = new ValueFormatter();

  @FXML
  private TextField voltageField;

  private LoudspeakerDesign design;
  private DesignActions designActions;

  private boolean refreshing;
  private TextFieldCommit<Voltage> voltageCommit;

  @FXML
  private void initialize() {
    voltageCommit = new TextFieldCommit<>(voltageField,
        text -> text.isBlank() ? null : Voltage.volts(formatter.parseValue(text).stripTrailingZeros().toPlainString()),
        this::commitVoltage);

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

    voltageCommit.tryCommit();
  }

  private void refresh() {
    refreshing = true;

    try {
      voltageField.setDisable(design == null);

      if (design == null) {
        voltageField.clear();
        return;
      }

      setParameterValue(voltageField, design.signal(), Signal::voltage, Voltage::volts);
      voltageCommit.synchronize();
    } finally {
      refreshing = false;
    }
  }

  private void clear() {
    refreshing = true;

    try {
      voltageField.clear();
      voltageCommit.synchronize();
      voltageField.setDisable(true);
    } finally {
      refreshing = false;
    }
  }

  private void commitVoltage(Voltage value) {
    if (design == null || designActions == null) return;
    ParameterValue<Voltage> parameter = value == null ? missing() : supplied(value);
    designActions.execute(new UpdateSignalCommand(design.id(), supplied(new Signal(parameter))));
  }

  private <T> ParameterValue<T> fetchParameterValue(TextField field, Function<String, T> transform) {
    var text = field.getText();

    return text == null || text.isBlank() ? missing() : supplied(transform.apply(text.trim()));
  }

  private <T, U> void setParameterValue(TextField field, ParameterValue<T> value, Function<T, ParameterValue<U>> parameter,
      Function<U, org.enclosurefx.math.Value> transform) {
    field.setText(value.optional().map(parameter).flatMap(ParameterValue::optional).map(transform).map(formatter::formatValue).orElse(""));
  }
}
