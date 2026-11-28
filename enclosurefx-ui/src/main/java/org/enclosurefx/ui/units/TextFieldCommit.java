package org.enclosurefx.ui.units;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Consumer;
import javafx.css.PseudoClass;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * Focus-scoped semantic commit for a plain TextField.
 *
 * <p>All entry points (Enter, blur, pending-edit flush) use tryCommit().
 * Programmatic refresh must call synchronize() after updating field text.
 * A callback receives only a semantically changed parsed value.
 */
public final class TextFieldCommit<T> {
  private static final PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");

  private final TextField field;
  private final Function<String, T> parser;
  private final Consumer<T> onCommit;
  private final EditBaseline<T> baseline;
  private boolean editing;
  private boolean committing;
  private String baselineText;

  public TextFieldCommit(TextField field, Function<String, T> parser, Consumer<T> onCommit) {
    this.field = Objects.requireNonNull(field);
    this.parser = Objects.requireNonNull(parser);
    this.onCommit = Objects.requireNonNull(onCommit);
    this.baseline = new EditBaseline<>(null);
    baselineText = field.getText();
    field.getProperties().put(TextFieldCommit.class, this);
    field.focusedProperty().addListener((observable, oldFocus, newFocus) -> {
      if (newFocus) {
        editing = true;
      } else if (oldFocus) {
        tryCommit();
        editing = false;
      }
    });
    field.setOnAction(event -> tryCommit());
    field.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
      if (event.getCode() == KeyCode.ESCAPE) {
        discardPendingEdit();
        event.consume();
      }
    });
  }

  private T parse(String text) {
    return parser.apply(text == null ? "" : text.trim());
  }

  /** Called after programmatic model-to-field refresh; never emits a command. */
  public void synchronize() {
    try {
      baseline.reset(parse(field.getText()));
      baselineText = field.getText();
      field.pseudoClassStateChanged(INVALID, false);
    } catch (IllegalArgumentException ex) {
      // An invalid pending edit is not a new model baseline.
    }
  }

  /** Discard pending text, without creating a model command. */
  public void discardPendingEdit() {
    field.setText(baselineText);
    field.pseudoClassStateChanged(INVALID, false);
  }

  /** @return false if the edited text could not be parsed. */
  public boolean tryCommit() {
    if (!editing || committing || field.isDisabled() || !field.isEditable()) return true;
    final T candidate;
    try {
      candidate = parse(field.getText());
    } catch (IllegalArgumentException ex) {
      field.pseudoClassStateChanged(INVALID, true);
      return false;
    }
    field.pseudoClassStateChanged(INVALID, false);
    if (!baseline.changed(candidate)) return true;
    committing = true;
    try {
      onCommit.accept(candidate);
      baseline.accept(candidate);
      baselineText = field.getText();
    } finally {
      committing = false;
    }
    return true;
  }
}
