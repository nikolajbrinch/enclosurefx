package org.enclosurefx.application.history;

/** Indexed snapshot storage; history navigation and eviction policy are not store concerns. */
public interface HistoryStore<T> {
  int size();

  T get(int index);

  void append(T value);

  /** Keep only the first {@code size} entries. */
  void truncate(int size);

  /** Drop the oldest entry. */
  void removeOldest();
}
