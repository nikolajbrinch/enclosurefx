package org.enclosurefx.serialization.v1.workspace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.WorkspaceState;
import org.enclosurefx.workspace.graph.DesignColourSlot;
import org.enclosurefx.workspace.graph.DesignLineStyle;
import org.junit.jupiter.api.Test;

class WorkspaceStateDocumentMapperTest {
  private final WorkspaceStateDocumentMapper mapper = new WorkspaceStateDocumentMapper();
  // UUID(0, 0) hashes to zero: its default palette colour is COLOR_01.
  private static final LoudspeakerDesignId FIXED_ID =
      new LoudspeakerDesignId(new UUID(0L, 0L));

  @Test
  void writesStableLowercaseEnumNames() {
    var id = FIXED_ID;
    var state = WorkspaceState.defaults()
        .withDesignColour(id, DesignColourSlot.COLOR_08)
        .withDesignLineStyle(id, DesignLineStyle.DASH_DOT);

    var document = mapper.toDocument(state);
    var key = id.value().toString();
    assertEquals("color_08", document.designColours().get(key));
    assertEquals("dash_dot", document.designLineStyles().get(key));
    assertEquals(DesignColourSlot.COLOR_08, mapper.fromDocument(document).colourSlotFor(id));
    assertEquals(DesignLineStyle.DASH_DOT, mapper.fromDocument(document).lineStyleFor(id));
  }

  @Test
  void defaultColourIsNotPersistedAsAnExplicitOverride() {
    var state = WorkspaceState.defaults()
        .withDesignColour(FIXED_ID, DesignColourSlot.COLOR_01);

    assertEquals(Map.of(), state.designColours());
    assertEquals(Map.of(), mapper.toDocument(state).designColours());
    assertEquals(DesignColourSlot.COLOR_01, mapper.fromDocument(mapper.toDocument(state))
        .colourSlotFor(FIXED_ID));
  }

  @Test
  void migratesLegacyZeroBasedNumbersIntoTypedEnums() {
    var id = LoudspeakerDesignId.create();
    var source = mapper.toDocument(WorkspaceState.defaults());
    var key = id.value().toString();
    var legacy = new WorkspaceStateDocument(source.windowBounds(), source.graphTypes(),
        source.activeDesignId(), source.checkedDesignIds(),
        Map.of(key, 7), Map.of(key, 3));

    var migrated = mapper.fromDocument(legacy);
    assertEquals(DesignColourSlot.COLOR_08, migrated.colourSlotFor(id));
    assertEquals(DesignLineStyle.DASH_DOT, migrated.lineStyleFor(id));
    assertEquals("color_08", mapper.toDocument(migrated).designColours().get(key));
    assertEquals("dash_dot", mapper.toDocument(migrated).designLineStyles().get(key));
  }

  @Test
  void rejectsUnknownIdentifiersRatherThanChangingTheirMeaning() {
    var id = LoudspeakerDesignId.create();
    var source = mapper.toDocument(WorkspaceState.defaults());
    var key = id.value().toString();
    var invalidColour = new WorkspaceStateDocument(source.windowBounds(), source.graphTypes(),
        source.activeDesignId(), source.checkedDesignIds(),
        Map.of(key, "color_99"), Map.of());
    var invalidStyle = new WorkspaceStateDocument(source.windowBounds(), source.graphTypes(),
        source.activeDesignId(), source.checkedDesignIds(),
        Map.of(), Map.of(key, "zigzag"));

    assertThrows(IllegalArgumentException.class, () -> mapper.fromDocument(invalidColour));
    assertThrows(IllegalArgumentException.class, () -> mapper.fromDocument(invalidStyle));
  }

  @Test
  void restoresLegacySixGraphSlotsToEightAndDefaultsToThreeByTwo() {
    var original = mapper.toDocument(WorkspaceState.defaults());
    var legacyTypes = original.graphTypes().subList(0, 6);
    var legacy = new WorkspaceStateDocument(original.windowBounds(), legacyTypes,
        original.activeDesignId(), original.checkedDesignIds(),
        original.designColours(), original.designLineStyles());
    var restored = mapper.fromDocument(legacy);
    assertEquals(org.enclosurefx.workspace.graph.GraphMatrix.THREE_BY_TWO, restored.graphMatrix());
    assertEquals(8, restored.graphTypes().size());
    assertEquals(legacyTypes, mapper.toDocument(restored).graphTypes().subList(0, 6));
  }

  @Test
  void storesAllEightGraphsAndChosenMatrix() {
    var state = WorkspaceState.defaults()
        .withGraphMatrix(org.enclosurefx.workspace.graph.GraphMatrix.FOUR_BY_TWO)
        .withGraphType(7, org.enclosurefx.workspace.graph.GraphType.RESPONSE);
    var document = mapper.toDocument(state);
    assertEquals("four_by_two", document.graphMatrix());
    assertEquals(8, document.graphTypes().size());
    assertEquals(state, mapper.fromDocument(document));
  }
}
