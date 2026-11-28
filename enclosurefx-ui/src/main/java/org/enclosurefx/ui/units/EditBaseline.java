package org.enclosurefx.ui.units;

import java.util.Objects;
import java.util.function.BiPredicate;

/**
 * Semantic commit gate for a single editor.
 *
 * <p>Model refresh resets the baseline without emitting a change. A successful
 * commit advances the baseline, so Enter followed by focus loss is a no-op.
 * The caller parses display text before calling {@link #changed(Object)}.
 */
public final class EditBaseline<T> {
  private T value;
  private final BiPredicate<T, T> equivalent;

  public EditBaseline(T value) {
    this(value, Objects::equals);
  }

  public EditBaseline(T value, BiPredicate<T, T> equivalent) {
    this.value = value;
    this.equivalent = Objects.requireNonNull(equivalent);
  }

  public void reset(T modelValue) {
    value = modelValue;
  }

  public boolean changed(T candidate) {
    return !equivalent.test(value, candidate);
  }

  public void accept(T candidate) {
    value = candidate;
  }

  public T value() {
    return value;
  }
}
