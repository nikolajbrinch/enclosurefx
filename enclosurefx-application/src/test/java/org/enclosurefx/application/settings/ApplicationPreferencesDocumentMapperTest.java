package org.enclosurefx.application.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import java.util.List;
import org.enclosurefx.workspace.graph.DesignLineStyle;

final class ApplicationPreferencesDocumentMapperTest {

  private final ApplicationPreferencesDocumentMapper mapper =
      new ApplicationPreferencesDocumentMapper();

  @Test
  void missingUnitSystemDefaultsToMillimetres() {
    var result = mapper.fromDocument(
        new ApplicationPreferencesDocument("DARK", null));
    assertEquals(Appearance.DARK, result.appearance());
    assertEquals(UnitSystem.METRIC_MM, result.unitSystem());
  }

  @Test
  void missingPreferencesUseDefaults() {
    assertEquals(ApplicationPreferences.defaults(), mapper.fromDocument(null));
  }

  @Test
  void customColourAndLinePalettesRoundTrip() {
    var colours = List.of("#AA0101", "#BB0202", "#CC0303", "#DD0404",
        "#EE0505", "#FF0606", "#110707", "#220808",
        "#330909", "#440A0A", "#550B0B", "#660C0C",
        "#770D0D", "#880E0E", "#990F0F", "#AA1010");
    var lines = List.of(DesignLineStyle.DOTTED, DesignLineStyle.SOLID,
        DesignLineStyle.DASH_DOT, DesignLineStyle.DASHED);
    var preferences = new ApplicationPreferences(Appearance.DARK, UnitSystem.METRIC_MM, colours, lines);
    assertEquals(preferences, mapper.fromDocument(mapper.toDocument(preferences)));
    assertEquals(ApplicationPreferences.defaults().graphPalette(),
        mapper.fromDocument(new ApplicationPreferencesDocument("SYSTEM", "METRIC_MM")).graphPalette());
    assertEquals(DesignLineStyle.DEFAULT_PALETTE,
        mapper.fromDocument(new ApplicationPreferencesDocument("SYSTEM", "METRIC_MM")).linePalette());
  }

  @Test
  void oldEightColourPaletteRetainsTheOriginalEntries() {
    var old = List.of("#000001", "#000002", "#000003", "#000004",
        "#000005", "#000006", "#000007", "#000008");
    var migrated = new ApplicationPreferences(Appearance.SYSTEM, UnitSystem.METRIC_MM, old);
    assertEquals(16, migrated.graphPalette().size());
    assertEquals(old, migrated.graphPalette().subList(0, 8));
  }

  @Test
  void graphWidthRoundTripsAndLegacyDocumentsDefaultToOne() {
    var settings = new ApplicationPreferences(Appearance.DARK, UnitSystem.METRIC_MM,
        null, null, 2.25);
    assertEquals(2.25, mapper.fromDocument(mapper.toDocument(settings)).graphLineWidth());
    var legacy = mapper.fromDocument(new ApplicationPreferencesDocument("SYSTEM", "METRIC_MM"));
    assertEquals(1.0, legacy.graphLineWidth());
    assertThrows(IllegalArgumentException.class, () ->
        new ApplicationPreferences(Appearance.SYSTEM, UnitSystem.METRIC_MM, null, null, 0.0));
    assertThrows(IllegalArgumentException.class, () ->
        new ApplicationPreferences(Appearance.SYSTEM, UnitSystem.METRIC_MM, null, null, Double.NaN));
  }

  @Test
  void startupRestorationIsOptInAndRoundTrips() {
    var legacy = mapper.fromDocument(new ApplicationPreferencesDocument("SYSTEM", "METRIC_MM"));
    assertEquals(false, legacy.openRecentWorkspaceOnStartup());

    var optedIn = new ApplicationPreferences(Appearance.SYSTEM, UnitSystem.METRIC_MM,
        null, null, 1.0, true);
    assertEquals(true, mapper.fromDocument(mapper.toDocument(optedIn)).openRecentWorkspaceOnStartup());
    assertEquals(false, ApplicationPreferences.defaults().openRecentWorkspaceOnStartup());
  }

  @Test
  void calculationPrecisionDefaultsForOlderSettingsAndRoundTrips() {
    var legacy = mapper.fromDocument(new ApplicationPreferencesDocument("SYSTEM", "METRIC_MM"));
    assertEquals(CalculationPrecision.FAST, legacy.calculationPrecision());
    for (var precision : CalculationPrecision.values()) {
      var preferences = new ApplicationPreferences(Appearance.DARK, UnitSystem.METRIC_MM,
          null, null, 1.0, false, precision);
      assertEquals(preferences, mapper.fromDocument(mapper.toDocument(preferences)));
    }
    var unknown = new ApplicationPreferencesDocument("SYSTEM", "METRIC_MM",
        null, null, null, null, "FUTURE_BACKEND");
    assertEquals(CalculationPrecision.FAST, mapper.fromDocument(unknown).calculationPrecision());
  }

  @Test
  void selectedUnitsRoundTrip() {
    for (var system : UnitSystem.values()) {
      var preferences = new ApplicationPreferences(Appearance.LIGHT, system);
      assertEquals(preferences, mapper.fromDocument(mapper.toDocument(preferences)));
    }
  }
}
