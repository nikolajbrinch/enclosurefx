package org.enclosurefx.workspace.graph;

/** Non-colour cue identifying a loudspeaker design on all graph types. */
public enum DesignLineStyle {
  SOLID(""),
  DASHED("10 6"),
  DOTTED("2 5"),
  DASH_DOT("10 5 2 5");

  public static final java.util.List<DesignLineStyle> DEFAULT_PALETTE = java.util.List.of(values());

  private final String dashArray;

  DesignLineStyle(String dashArray) {
    this.dashArray = dashArray;
  }

  public String persistentId() {
    return name().toLowerCase(java.util.Locale.ROOT);
  }

  public static DesignLineStyle fromPersistentId(String id) {
    return valueOf(id.toUpperCase(java.util.Locale.ROOT));
  }

  public String dashArray() {
    return dashArray;
  }
}
