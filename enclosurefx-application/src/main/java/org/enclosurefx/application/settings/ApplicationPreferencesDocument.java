package org.enclosurefx.application.settings;

public record ApplicationPreferencesDocument(String appearance, String unitSystem, java.util.List<String> graphPalette, java.util.List<String> linePalette, Double graphLineWidth, Boolean openRecentWorkspaceOnStartup, String calculationPrecision) {
  public ApplicationPreferencesDocument(String appearance, String unitSystem,
      java.util.List<String> graphPalette, java.util.List<String> linePalette,
      Double graphLineWidth, Boolean openRecentWorkspaceOnStartup) {
    this(appearance, unitSystem, graphPalette, linePalette, graphLineWidth, openRecentWorkspaceOnStartup, null);
  }

  public ApplicationPreferencesDocument(String appearance, String unitSystem) {
    this(appearance, unitSystem, null, null, null, null, null);
  }

  public ApplicationPreferencesDocument(String appearance, String unitSystem,
      java.util.List<String> graphPalette, java.util.List<String> linePalette) {
    this(appearance, unitSystem, graphPalette, linePalette, null, null, null);
  }
  public ApplicationPreferencesDocument(String appearance, String unitSystem,
      java.util.List<String> graphPalette, java.util.List<String> linePalette, Double graphLineWidth) {
    this(appearance, unitSystem, graphPalette, linePalette, graphLineWidth, null, null);
  }
}
