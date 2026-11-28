package org.enclosurefx.workspace.graph;

/** Visibility of major and minor grid lines along each chart axis. */
public record GridPreferences(boolean xMajor, boolean xMinor, boolean yMajor, boolean yMinor) {
  public static GridPreferences defaults() {
    return new GridPreferences(true, true, true, false);
  }
}
