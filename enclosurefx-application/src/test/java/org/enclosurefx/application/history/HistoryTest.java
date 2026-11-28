package org.enclosurefx.application.history;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HistoryTest {
  @Test
  void navigatesThroughSnapshots() {
    var history = new History<>("initial", new InMemoryHistoryStore<>(),
        new HistorySettings(4));

    assertFalse(history.canUndo());
    assertFalse(history.canRedo());
    assertTrue(history.record("first"));
    assertTrue(history.record("second"));
    assertEquals("first", history.undo().orElseThrow());
    assertEquals("initial", history.undo().orElseThrow());
    assertTrue(history.undo().isEmpty());
    assertEquals("first", history.redo().orElseThrow());
    assertEquals("second", history.redo().orElseThrow());
    assertTrue(history.redo().isEmpty());
  }

  @Test
  void recordingAfterUndoDiscardsRedoBranch() {
    var history = new History<>(0, new InMemoryHistoryStore<>(),
        new HistorySettings(5));
    history.record(1);
    history.record(2);
    assertEquals(1, history.undo().orElseThrow().intValue());

    assertFalse(history.record(1));
    assertTrue(history.canRedo());

    assertTrue(history.record(3));
    assertFalse(history.canRedo());
    assertEquals(1, history.undo().orElseThrow().intValue());
    assertEquals(3, history.redo().orElseThrow().intValue());
  }

  @Test
  void evictsOldestSnapshotsWithoutChangingCurrentState() {
    var history = new History<>(0, new InMemoryHistoryStore<>(),
        new HistorySettings(3));
    for (int value = 1; value <= 5; value++) {
      history.record(value);
    }

    assertEquals(5, history.current().intValue());
    assertEquals(4, history.undo().orElseThrow().intValue());
    assertEquals(3, history.undo().orElseThrow().intValue());
    assertTrue(history.undo().isEmpty());
    assertEquals(4, history.redo().orElseThrow().intValue());
    assertEquals(5, history.redo().orElseThrow().intValue());
  }

  @Test
  void capacityOfOneRetainsOnlyCurrentState() {
    var history = new History<>("A", new InMemoryHistoryStore<>(),
        new HistorySettings(1));
    history.record("B");
    assertEquals("B", history.current());
    assertFalse(history.canUndo());
  }

  @Test
  void rejectsInvalidSettingsAndNonemptyStores() {
    assertThrows(IllegalArgumentException.class, () -> new HistorySettings(0));
    var store = new InMemoryHistoryStore<String>();
    store.append("stale");
    assertThrows(IllegalArgumentException.class,
        () -> new History<>("A", store, HistorySettings.defaults()));
  }
}
