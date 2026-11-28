package org.enclosurefx.application.history;

/** Maximum number of retained states, including the current state. */
public record HistorySettings(int maxEntries) {
  public static final int DEFAULT_MAX_ENTRIES = 101;

  public HistorySettings {
    if (maxEntries < 1) {
      throw new IllegalArgumentException("maxEntries must be positive");
    }
  }

  public static HistorySettings defaults() {
    return new HistorySettings(DEFAULT_MAX_ENTRIES);
  }
}
