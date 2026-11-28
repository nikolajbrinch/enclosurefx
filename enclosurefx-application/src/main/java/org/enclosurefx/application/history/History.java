package org.enclosurefx.application.history;

import java.util.Objects;
import java.util.Optional;

/** Bounded snapshot history with an independent, pluggable storage backend. */
public final class History<T> {
  private final HistoryStore<T> store;
  private final HistorySettings settings;
  private int cursor;

  public History(T initial, HistoryStore<T> store, HistorySettings settings) {
    this.store = Objects.requireNonNull(store);
    this.settings = Objects.requireNonNull(settings);
    if (store.size() != 0) {
      throw new IllegalArgumentException("HistoryStore must initially be empty");
    }
    store.append(Objects.requireNonNull(initial));
    cursor = 0;
  }

  public T current() {
    return store.get(cursor);
  }

  public boolean record(T state) {
    Objects.requireNonNull(state);
    if (current().equals(state)) {
      return false;
    }

    store.truncate(cursor + 1);
    store.append(state);
    cursor++;
    while (store.size() > settings.maxEntries()) {
      store.removeOldest();
      cursor--;
    }
    return true;
  }

  public boolean canUndo() {
    return cursor > 0;
  }

  public boolean canRedo() {
    return cursor + 1 < store.size();
  }

  public Optional<T> undoEntry() {
    return canUndo() ? Optional.of(current()) : Optional.empty();
  }

  public Optional<T> redoEntry() {
    return canRedo() ? Optional.of(store.get(cursor + 1)) : Optional.empty();
  }

  public Optional<T> undo() {
    if (!canUndo()) {
      return Optional.empty();
    }
    return Optional.of(store.get(--cursor));
  }

  public Optional<T> redo() {
    if (!canRedo()) {
      return Optional.empty();
    }
    return Optional.of(store.get(++cursor));
  }
}
