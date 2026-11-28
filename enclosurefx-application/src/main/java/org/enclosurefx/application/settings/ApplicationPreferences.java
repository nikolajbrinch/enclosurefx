package org.enclosurefx.application.settings;

public record ApplicationPreferences(Appearance appearance, UnitSystem unitSystem, java.util.List<String> graphPalette,
    java.util.List<org.enclosurefx.workspace.graph.DesignLineStyle> linePalette, double graphLineWidth, boolean openRecentWorkspaceOnStartup, CalculationPrecision calculationPrecision) {

  public static final CalculationPrecision DEFAULT_CALCULATION_PRECISION = CalculationPrecision.FAST;
  public static final double DEFAULT_GRAPH_LINE_WIDTH = 1.0;

  public ApplicationPreferences {
    if (calculationPrecision == null) {
      calculationPrecision = DEFAULT_CALCULATION_PRECISION;
    }
    if (appearance == null) {
      appearance = Appearance.SYSTEM;
    }
    // Older application settings contain eight entries; keep their indices stable.
    if (graphPalette != null && graphPalette.size() == 8) {
      var upgraded = new java.util.ArrayList<>(graphPalette);
      upgraded.addAll(org.enclosurefx.workspace.graph.DesignColourPalette.COLOURS.subList(8, 16));
      graphPalette = upgraded;
    }
    graphPalette = graphPalette == null ? org.enclosurefx.workspace.graph.DesignColourPalette.COLOURS : java.util.List.copyOf(graphPalette);
    if (graphPalette.size() != org.enclosurefx.workspace.graph.DesignColourPalette.COLOURS.size()
        || graphPalette.stream().anyMatch(c -> c == null || !c.matches("(?i)#[0-9a-f]{6}"))) {
      throw new IllegalArgumentException("Invalid graph palette");
    }
    linePalette = linePalette == null ? org.enclosurefx.workspace.graph.DesignLineStyle.DEFAULT_PALETTE : java.util.List.copyOf(linePalette);
    if (linePalette.size() != org.enclosurefx.workspace.graph.DesignLineStyle.DEFAULT_PALETTE.size()) {
      throw new IllegalArgumentException("Invalid line palette");
    }
    if (!Double.isFinite(graphLineWidth) || graphLineWidth < 0.25 || graphLineWidth > 10.0) {
      throw new IllegalArgumentException("Invalid graph line width");
    }
    if (unitSystem == null) {
      unitSystem = UnitSystem.METRIC_MM;
    }
  }

  public ApplicationPreferences(Appearance appearance, UnitSystem unitSystem,
      java.util.List<String> graphPalette,
      java.util.List<org.enclosurefx.workspace.graph.DesignLineStyle> linePalette,
      double graphLineWidth, boolean openRecentWorkspaceOnStartup) {
    this(appearance, unitSystem, graphPalette, linePalette, graphLineWidth,
        openRecentWorkspaceOnStartup, DEFAULT_CALCULATION_PRECISION);
  }

  public ApplicationPreferences(Appearance appearance, UnitSystem unitSystem) {
    this(appearance, unitSystem, null, null, DEFAULT_GRAPH_LINE_WIDTH, false);
  }

  public ApplicationPreferences(Appearance appearance, UnitSystem unitSystem, java.util.List<String> graphPalette) {
    this(appearance, unitSystem, graphPalette, null, DEFAULT_GRAPH_LINE_WIDTH, false);
  }

  public ApplicationPreferences(Appearance appearance, UnitSystem unitSystem,
      java.util.List<String> graphPalette,
      java.util.List<org.enclosurefx.workspace.graph.DesignLineStyle> linePalette) {
    this(appearance, unitSystem, graphPalette, linePalette, DEFAULT_GRAPH_LINE_WIDTH, false);
  }

  public ApplicationPreferences(Appearance appearance, UnitSystem unitSystem,
      java.util.List<String> graphPalette,
      java.util.List<org.enclosurefx.workspace.graph.DesignLineStyle> linePalette,
      double graphLineWidth) {
    this(appearance, unitSystem, graphPalette, linePalette, graphLineWidth, false);
  }

  public static ApplicationPreferences defaults() {
    return new ApplicationPreferences(Appearance.SYSTEM, UnitSystem.METRIC_MM);
  }
}
