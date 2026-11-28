package org.enclosurefx.application.history;

import java.util.ArrayList;
import java.util.Objects;

public final class InMemoryHistoryStore<T> implements HistoryStore<T> {
  private final ArrayList<T> entries = new ArrayList<>();

  @Override
  public int size() {
    return entries.size();
  }

  @Override
  public T get(int index) {
    return entries.get(index);
  }

  @Override
  public void append(T value) {
    entries.add(Objects.requireNonNull(value));
  }

  @Override
  public void truncate(int size) {
    if (size < 0 || size > entries.size()) {
      throw new IndexOutOfBoundsException(size);
    }
    entries.subList(size, entries.size()).clear();
  }

  @Override
  public void removeOldest() {
    entries.removeFirst();
  }
}
