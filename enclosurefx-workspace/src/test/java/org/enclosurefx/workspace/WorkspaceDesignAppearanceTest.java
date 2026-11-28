package org.enclosurefx.workspace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.graph.DesignLineStyle;
import org.enclosurefx.workspace.graph.DesignColourSlot;
import org.junit.jupiter.api.Test;

class WorkspaceDesignAppearanceTest {

  @Test
  void selectionsArePaletteSlotsAndSurviveOtherStateChanges() {
    var a = LoudspeakerDesignId.create();
    var b = LoudspeakerDesignId.create();
    var initial = WorkspaceState.defaults();
    var chosen = initial.withDesignColour(a, DesignColourSlot.COLOR_04).withDesignLineStyle(a, DesignLineStyle.DOTTED);
    assertEquals(DesignColourSlot.COLOR_04, chosen.colourSlotFor(a));
    assertEquals(DesignLineStyle.DOTTED, chosen.lineStyleFor(a));
    assertEquals(chosen.designColours(), chosen.withDesignSelection(b, java.util.Set.of(a)).designColours());
    assertEquals(chosen.designLineStyles(), chosen.withGraphType(0, chosen.graphTypes().get(0)).designLineStyles());
    assertNotEquals(chosen, initial);
    assertEquals(chosen, chosen.withDesignColour(a, DesignColourSlot.COLOR_04).withDesignLineStyle(a, DesignLineStyle.DOTTED));
    assertEquals(initial.colourSlotFor(b), chosen.colourSlotFor(b));
    assertEquals(DesignLineStyle.SOLID, chosen.lineStyleFor(b));
  }

  @Test
  void slotIdentityIsStableAcrossPresentationOrder() {
    var id = LoudspeakerDesignId.create();
    var state = WorkspaceState.defaults()
        .withDesignColour(id, DesignColourSlot.COLOR_16)
        .withDesignLineStyle(id, DesignLineStyle.DASH_DOT);
    assertEquals(DesignColourSlot.COLOR_16, state.colourSlotFor(id));
    assertEquals("color_16", state.colourSlotFor(id).persistentId());
    assertEquals(15, state.colourSlotFor(id).palettePosition());
    assertEquals(DesignLineStyle.DASH_DOT, state.lineStyleFor(id));
    assertThrows(NullPointerException.class, () -> state.withDesignColour(id, null));
    assertThrows(NullPointerException.class, () -> state.withDesignLineStyle(id, null));
    assertThrows(IllegalArgumentException.class, () -> DesignColourSlot.fromLegacyIndex(16));
    assertThrows(IllegalArgumentException.class, () -> DesignColourSlot.fromPersistentId("unknown"));
  }
}
