package org.enclosurefx.application.settings;

public final class ApplicationPreferencesDocumentMapper {

  public ApplicationPreferencesDocument toDocument(ApplicationPreferences preferences) {
    return new ApplicationPreferencesDocument(
        preferences.appearance().name(),
        preferences.unitSystem().name(), preferences.graphPalette(),
        preferences.linePalette().stream().map(Enum::name).toList(), preferences.graphLineWidth(),
        preferences.openRecentWorkspaceOnStartup(), preferences.calculationPrecision().name());
  }

  public ApplicationPreferences fromDocument(ApplicationPreferencesDocument document) {
    if (document == null) {
      return ApplicationPreferences.defaults();
    }

    var appearance = document.appearance() == null
        ? Appearance.SYSTEM
        : Appearance.valueOf(document.appearance());

    var units = document.unitSystem() == null
        ? UnitSystem.METRIC_MM
        : UnitSystem.valueOf(document.unitSystem());

    return new ApplicationPreferences(appearance, units, document.graphPalette(),
        readLinePalette(document.linePalette()), document.graphLineWidth() == null
            ? ApplicationPreferences.DEFAULT_GRAPH_LINE_WIDTH : document.graphLineWidth(),
        Boolean.TRUE.equals(document.openRecentWorkspaceOnStartup()), readPrecision(document.calculationPrecision()));
  }
  private CalculationPrecision readPrecision(String value) {
    if (value == null) {
      return ApplicationPreferences.DEFAULT_CALCULATION_PRECISION;
    }
    try {
      return CalculationPrecision.valueOf(value);
    } catch (IllegalArgumentException invalid) {
      return ApplicationPreferences.DEFAULT_CALCULATION_PRECISION;
    }
  }

  private java.util.List<org.enclosurefx.workspace.graph.DesignLineStyle> readLinePalette(java.util.List<String> values) {
    if (values == null) {
      return null;
    }
    try {
      return values.stream().map(org.enclosurefx.workspace.graph.DesignLineStyle::valueOf).toList();
    } catch (IllegalArgumentException | NullPointerException invalid) {
      return null;
    }
  }
}
