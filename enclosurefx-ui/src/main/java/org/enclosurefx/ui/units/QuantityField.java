package org.enclosurefx.ui.units;

import java.util.Objects;
import java.math.BigDecimal;
import java.util.function.Consumer;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.MapChangeListener;
import javafx.css.PseudoClass;
import javafx.scene.Parent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.enclosurefx.math.Values;
import org.enclosurefx.ui.ValueFormatter;

/**
 * Displays a physical quantity in a selected unit, preserving the original
 * domain value across presentation changes.
 *
 * <p>Enter or focus loss commits user edits. Blank input means null. Invalid
 * input remains visible with the "invalid" CSS pseudo-class and does not
 * invoke the commit callback.
 */
public class QuantityField<T> extends TextField {

  private static final PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");

  private final ValueFormatter formatter = new ValueFormatter();
  private final ObjectProperty<T> quantity = new SimpleObjectProperty<>(this, "quantity");
  private final ObjectProperty<Unit<T>> unit = new SimpleObjectProperty<>(this, "unit");
  private final ObjectProperty<Label> unitLabel = new SimpleObjectProperty<>(this, "unitLabel");
  private final ObjectProperty<Consumer<T>> onQuantityCommit =
      new SimpleObjectProperty<>(this, "onQuantityCommit");
  private final IntegerProperty fractionDigits = new SimpleIntegerProperty(this, "fractionDigits", 6);

  private final ChangeListener<UnitProfile> profileListener =
      (observable, previous, current) -> applyProfile(current);
  private final MapChangeListener<Object, Object> scenePropertiesListener =
      change -> connectManager();
  private UnitManager manager;
  private Parent observedRoot;
  private UnitRole unitRole;

  private boolean refreshing;
  private boolean edited;
  private String baselineText = "";
  private BigDecimal baselineDisplayValue;

  public QuantityField() {
    textProperty().addListener((observable, oldValue, newValue) -> {
      if (!refreshing) {
        edited = true;
        pseudoClassStateChanged(INVALID, false);
      }
    });
    quantity.addListener((observable, oldValue, newValue) -> refresh());
    unit.addListener((observable, oldValue, newValue) -> {
      updateUnitLabel();
      refresh();
    });
    unitLabel.addListener((observable, oldValue, newValue) -> updateUnitLabel());
    fractionDigits.addListener((observable, oldValue, newValue) -> refresh());
    focusedProperty().addListener((observable, wasFocused, isFocused) -> {
      if (isFocused) {
        baselineText = getText();
        baselineDisplayValue = displayNumber(baselineText);
      }
      if (wasFocused && !isFocused && edited) {
        commit();
      }
    });
    setOnAction(event -> commit());
    addEventFilter(KeyEvent.KEY_PRESSED, event -> {
      if (event.getCode() == KeyCode.ESCAPE && edited) {
        refresh();
        event.consume();
      }
    });
    sceneProperty().addListener((observable, previous, current) -> connectManager());
  }

  /** Unit role configured once (typically from FXML). */
  public final void setUnitRole(UnitRole role) {
    unitRole = Objects.requireNonNull(role);
    if (manager != null) {
      applyProfile(manager.profile());
    }
  }

  public final UnitRole getUnitRole() {
    return unitRole;
  }

  private void connectManager() {
    if (observedRoot != null) {
      observedRoot.getProperties().removeListener(scenePropertiesListener);
      observedRoot = null;
    }
    var scene = getScene();
    if (scene != null) {
      observedRoot = scene.getRoot();
      observedRoot.getProperties().addListener(scenePropertiesListener);
    }
    var next = UnitManager.forScene(scene);
    if (next != manager) {
      if (manager != null) {
        manager.profileProperty().removeListener(profileListener);
      }
      manager = next;
      if (manager != null) {
        manager.profileProperty().addListener(profileListener);
      }
    }
    if (manager != null) {
      applyProfile(manager.profile());
    }
  }

  @SuppressWarnings("unchecked")
  private void applyProfile(UnitProfile profile) {
    if (unitRole != null) {
      setUnit((Unit<T>) unitRole.resolve(profile));
    }
  }

  public final ObjectProperty<T> quantityProperty() {
    return quantity;
  }

  public final T getQuantity() {
    return quantity.get();
  }

  public final void setQuantity(T value) {
    quantity.set(value);
    refresh();
  }

  public final ObjectProperty<Unit<T>> unitProperty() {
    return unit;
  }

  public final Unit<T> getUnit() {
    return unit.get();
  }

  public final void setUnit(Unit<T> value) {
    unit.set(value);
  }

  public final ObjectProperty<Label> unitLabelProperty() {
    return unitLabel;
  }

  public final Label getUnitLabel() {
    return unitLabel.get();
  }

  public final void setUnitLabel(Label label) {
    unitLabel.set(label);
  }

  public final ObjectProperty<Consumer<T>> onQuantityCommitProperty() {
    return onQuantityCommit;
  }

  public final Consumer<T> getOnQuantityCommit() {
    return onQuantityCommit.get();
  }

  public final void setOnQuantityCommit(Consumer<T> callback) {
    onQuantityCommit.set(callback);
  }

  public final IntegerProperty fractionDigitsProperty() {
    return fractionDigits;
  }

  public final int getFractionDigits() {
    return fractionDigits.get();
  }

  public final void setFractionDigits(int digits) {
    if (digits < 0) {
      throw new IllegalArgumentException("fractionDigits must be non-negative");
    }
    fractionDigits.set(digits);
  }

  /**
   * Attempts to commit user-edited text using the current display unit.
   * Programmatic updates and presentation changes never emit callbacks.
   *
   * @return whether the text was valid
   */
  public final boolean commit() {
    if (!edited || !isEditable() || isDisabled()) {
      return true;
    }
    // The field can round the underlying quantity for display. Restoring the
    // visible baseline is still a no-op, even if parsing loses that precision.
    if (Objects.equals(getText(), baselineText)) {
      edited = false;
      return true;
    }

    var selectedUnit = unit.get();
    if (selectedUnit == null) {
      throw new IllegalStateException("QuantityField requires a unit before committing");
    }

    final T parsed;
    final BigDecimal inputNumber;
    try {
      var text = getText();
      inputNumber = text == null || text.isBlank()
          ? null : DecimalInputParser.parse(text);
      parsed = inputNumber == null ? null
          : selectedUnit.fromDisplay(Values.decimal(inputNumber));
    } catch (IllegalArgumentException exception) {
      pseudoClassStateChanged(INVALID, true);
      return false;
    }

    edited = false;
    pseudoClassStateChanged(INVALID, false);
    if (equivalentDisplayValues(baselineDisplayValue, inputNumber)) {
      refresh();
      return true;
    }
    var previous = quantity.get();
    if (!Objects.equals(previous, parsed)) {
      quantity.set(parsed);
      var callback = onQuantityCommit.get();
      if (callback != null) {
        callback.accept(parsed);
      }
    }
    refresh();
    return true;
  }

  /**
   * Re-renders the stored quantity, rather than re-parsing rounded text.
   * An application can use this for a deliberate discard of an invalid edit.
   */
  public final void refresh() {
    refreshing = true;
    try {
      var selectedUnit = unit.get();
      var current = quantity.get();
      setText(selectedUnit == null || current == null
          ? ""
          : formatter.formatNumericValue(
              selectedUnit.toDisplay(current), getFractionDigits()));
      edited = false;
      baselineText = getText();
      baselineDisplayValue = displayNumber(baselineText);
      pseudoClassStateChanged(INVALID, false);
    } finally {
      refreshing = false;
    }
  }

  private static BigDecimal displayNumber(String text) {
    if (text == null || text.isBlank()) return null;
    try {
      return DecimalInputParser.parse(text);
    } catch (IllegalArgumentException ex) {
      return null;
    }
  }

  private static boolean equivalentDisplayValues(BigDecimal left, BigDecimal right) {
    return left == null || right == null ? left == right : left.compareTo(right) == 0;
  }

  private void updateUnitLabel() {
    var label = unitLabel.get();
    if (label != null) {
      var current = unit.get();
      label.setText(current == null ? "" : current.symbol());
    }
  }
}
