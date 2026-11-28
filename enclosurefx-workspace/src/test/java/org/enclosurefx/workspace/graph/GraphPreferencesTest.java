package org.enclosurefx.workspace.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GraphPreferencesTest {

  @Test
  void defaultsUseSharedFrequencyRangeAndAutomaticY() {
    var preferences = GraphPreferences.defaults();
    for (var type : GraphType.values()) {
      assertEquals(new AxisRange(5.0, 25_000.0), preferences.x().forType(type));
      assertTrue(preferences.y().forType(type).isAuto());
    }
  }

  @Test
  void sharedXAndIndividualYRemainIndependent() {
    var x = XAxisPreferences.defaults().withAll(new AxisRange(20.0, 400.0));
    var y = YAxisPreferences.defaults().withIndividual(true)
        .withType(GraphType.SPL, new AxisRange(75.0, 105.0));
    var preferences = new GraphPreferences(x, y);

    assertEquals(new AxisRange(20.0, 400.0), preferences.x().forType(GraphType.IMPEDANCE));
    assertTrue(preferences.y().forType(GraphType.IMPEDANCE).isAuto());
    assertEquals(new AxisRange(75.0, 105.0), preferences.y().forType(GraphType.SPL));
  }

  @Test
  void resettingAutoUsesScopeRatherThanSlot() {
    var x = XAxisPreferences.defaults().withAll(new AxisRange(20.0, 400.0));
    var y = YAxisPreferences.defaults().withIndividual(true)
        .withType(GraphType.SPL, new AxisRange(75.0, 105.0))
        .withType(GraphType.IMPEDANCE, new AxisRange(0.0, 40.0));
    var updated = new GraphPreferences(x, y).resetAuto(GraphType.SPL);
    assertTrue(updated.x().forType(GraphType.IMPEDANCE).isAuto());
    assertTrue(updated.y().forType(GraphType.SPL).isAuto());
    assertEquals(new AxisRange(0.0, 40.0), updated.y().forType(GraphType.IMPEDANCE));
  }

  @Test
  void manualRangesRequireBothBounds() {
    assertThrows(IllegalArgumentException.class, () -> new AxisRange(20.0, null));
    assertThrows(IllegalArgumentException.class, () -> new AxisRange(null, 100.0));
  }

  @Test
  void logarithmicFrequencyRequiresPositiveBounds() {
    assertThrows(IllegalArgumentException.class,
        () -> XAxisPreferences.defaults().withAll(new AxisRange(0.0, 100.0)));
  }
}
