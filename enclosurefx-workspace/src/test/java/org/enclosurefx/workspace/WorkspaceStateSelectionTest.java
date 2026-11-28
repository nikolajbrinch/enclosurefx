package org.enclosurefx.workspace;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.junit.jupiter.api.Test;

class WorkspaceStateSelectionTest {
  @Test
  void selectionIsImmutableAndPreservedByGraphChanges() {
    var a = LoudspeakerDesignId.create();
    var b = LoudspeakerDesignId.create();
    var initial = WorkspaceState.defaults();
    var selected = initial.withDesignSelection(a, Set.of(a, b));
    assertNull(initial.activeDesignId());
    assertTrue(initial.checkedDesignIds().isEmpty());
    assertEquals(a, selected.activeDesignId());
    assertEquals(Set.of(a, b), selected.checkedDesignIds());
    var switched = selected.withDesignSelection(b, selected.checkedDesignIds());
    assertEquals(Set.of(a, b), switched.checkedDesignIds());
    assertEquals(b, switched.activeDesignId());
    var unchecked = switched.withDesignSelection(b, Set.of(a));
    assertEquals(Set.of(a), unchecked.checkedDesignIds());
    assertEquals(b, unchecked.activeDesignId());
    assertEquals(selected.activeDesignId(),
        selected.withGraphType(0, selected.graphTypes().getFirst()).activeDesignId());
    assertEquals(selected.checkedDesignIds(),
        selected.withWindowBounds(null).checkedDesignIds());
  }

  @Test
  void shrinkingGraphMatrixDoesNotDiscardHiddenGraphTypes() {
    var initial = WorkspaceState.defaults()
        .withGraphMatrix(org.enclosurefx.workspace.graph.GraphMatrix.FOUR_BY_TWO)
        .withGraphType(7, org.enclosurefx.workspace.graph.GraphType.RESPONSE);
    var narrowed = initial.withGraphMatrix(org.enclosurefx.workspace.graph.GraphMatrix.TWO_BY_ONE);
    assertEquals(8, narrowed.graphTypes().size());
    assertEquals(initial.graphTypes(), narrowed.graphTypes());
    assertEquals(initial.graphTypes(),
        narrowed.withGraphMatrix(org.enclosurefx.workspace.graph.GraphMatrix.FOUR_BY_TWO)
            .graphTypes());
  }
}
