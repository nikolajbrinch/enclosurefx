package org.enclosurefx.application.command;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.application.design.DesignDefaults;
import org.enclosurefx.application.design.LoudspeakerDesignFactory;
import org.enclosurefx.application.workspace.WorkspaceSession;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.parameter.CalculatedValue;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.workspace.Workspace;
import org.junit.jupiter.api.Test;

class VentedTransitionCommandsTest {
  private WorkspaceSession session() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    var vented = new VentedEnclosure(
        supplied(Volume.litres("30")),
        DesignDefaults.enclosureLosses(),
        missing(),
        Port.emptyCircular().withGeometry(
            new CircularPortGeometry(supplied(Length.millimetres("90")))),
        DesignDefaults.qp());
    workspace.addDesign(design.withLoudspeaker(design.loudspeaker().withEnclosure(vented)));
    return WorkspaceSession.create(workspace);
  }

  private VentedEnclosure enclosure(WorkspaceSession session) {
    return (VentedEnclosure) session.workspace().designs().getFirst().loudspeaker().enclosure();
  }

  @Test
  void suppliedTuningControlsLengthAfterVolumeAndGeometryChanges() {
    var session = session();
    var id = session.workspace().designs().getFirst().id();

    assertTrue(session.execute(new UpdateTuningCommand(id, supplied(Frequency.hertz("60")))));
    var originalLength = enclosure(session).port().length();
    assertInstanceOf(CalculatedValue.class, originalLength);

    assertTrue(session.execute(new UpdateEnclosureVolumeCommand(id, supplied(Volume.litres("40")))));
    assertEquals(supplied(Frequency.hertz("60")), enclosure(session).tuning());
    assertInstanceOf(CalculatedValue.class, enclosure(session).port().length());
    assertNotEquals(originalLength, enclosure(session).port().length());

    var afterVolume = enclosure(session);
    assertTrue(session.execute(new UpdatePortDiameterCommand(id, supplied(Length.millimetres("100")))));
    assertEquals(afterVolume.tuning(), enclosure(session).tuning());
    assertInstanceOf(CalculatedValue.class, enclosure(session).port().length());
    assertNotEquals(afterVolume.port().length(), enclosure(session).port().length());
  }

  @Test
  void suppliedLengthControlsTuningAfterVolumeChangeAndUndoRestoresBoth() {
    var session = session();
    var id = session.workspace().designs().getFirst().id();

    assertTrue(session.execute(new UpdatePortLengthCommand(id, supplied(Length.millimetres("200")))));
    var before = enclosure(session);
    assertInstanceOf(SuppliedValue.class, before.port().length());
    assertInstanceOf(CalculatedValue.class, before.tuning());

    assertTrue(session.execute(new UpdateEnclosureVolumeCommand(id, supplied(Volume.litres("40")))));
    var changed = enclosure(session);
    assertEquals(before.port().length(), changed.port().length());
    assertInstanceOf(CalculatedValue.class, changed.tuning());
    assertNotEquals(before.tuning(), changed.tuning());

    assertTrue(session.undo());
    assertEquals(before, enclosure(session));
    assertTrue(session.redo());
    assertEquals(changed, enclosure(session));

    session.markSaved(java.nio.file.Path.of("test.efx"));
    assertFalse(session.execute(new UpdateEnclosureVolumeCommand(id, supplied(Volume.litres("40")))));
    assertFalse(session.dirty());
  }

  @Test
  void explicitlyEditingLengthOverridesPreviouslySuppliedTuning() {
    var session = session();
    var id = session.workspace().designs().getFirst().id();
    assertTrue(session.execute(new UpdateTuningCommand(id, supplied(Frequency.hertz("60")))));
    assertInstanceOf(SuppliedValue.class, enclosure(session).tuning());

    assertTrue(session.execute(new UpdatePortLengthCommand(id, supplied(Length.millimetres("250")))));
    assertEquals(supplied(Length.millimetres("250")), enclosure(session).port().length());
    assertInstanceOf(CalculatedValue.class, enclosure(session).tuning());
  }
  @Test
  void unchangedCommandDoesNotRecordHistoryOrDirtyWorkspace() {
    var session = session();
    var id = session.workspace().designs().getFirst().id();
    var volume = enclosure(session).netVolume();
    session.markSaved(java.nio.file.Path.of("test.efx"));

    assertFalse(session.execute(new UpdateEnclosureVolumeCommand(id, volume)));
    assertFalse(session.dirty());
    assertFalse(session.canUndo());
    assertFalse(session.canRedo());
  }

  @Test
  void changedCommandRecordsOneRevisionAndNoOpPreservesRedo() {
    var session = session();
    var id = session.workspace().designs().getFirst().id();
    var originalVolume = enclosure(session).netVolume();

    assertTrue(session.execute(
        new UpdateEnclosureVolumeCommand(id, supplied(Volume.litres("40")))));
    assertTrue(session.canUndo());
    assertTrue(session.undo());
    assertTrue(session.canRedo());

    assertFalse(session.execute(new UpdateEnclosureVolumeCommand(id, originalVolume)));
    assertTrue(session.canRedo());
  }

  @Test
  void undoToSavedRevisionClearsDirtyAndRedoRestoresIt() {
    var session = session();
    var id = session.workspace().designs().getFirst().id();
    session.markSaved(java.nio.file.Path.of("test.efx"));

    assertTrue(session.execute(
        new UpdateEnclosureVolumeCommand(id, supplied(Volume.litres("40")))));
    assertTrue(session.dirty());

    assertTrue(session.undo());
    assertFalse(session.dirty());
    assertTrue(session.redo());
    assertTrue(session.dirty());
  }

  @Test
  void savepointCanBeEstablishedInMiddleOfHistory() {
    var session = session();
    var id = session.workspace().designs().getFirst().id();

    assertTrue(session.execute(
        new UpdateEnclosureVolumeCommand(id, supplied(Volume.litres("40")))));
    session.markSaved(java.nio.file.Path.of("test.efx"));
    assertFalse(session.dirty());

    assertTrue(session.execute(
        new UpdateEnclosureVolumeCommand(id, supplied(Volume.litres("50")))));
    assertTrue(session.dirty());

    assertTrue(session.undo());
    assertFalse(session.dirty());

    assertTrue(session.undo());
    assertTrue(session.dirty());
    assertTrue(session.redo());
    assertFalse(session.dirty());
    assertTrue(session.redo());
    assertTrue(session.dirty());
  }

  @Test
  void saveAsAnUnchangedWorkspaceRemainsClean() {
    var session = session();
    session.markSaved(java.nio.file.Path.of("first.efx"));
    assertFalse(session.dirty());
    session.markSaved(java.nio.file.Path.of("second.efx"));
    assertFalse(session.dirty());
  }

  @Test
  void undoToInitialContentIsCleanEvenIfRedoBranchIsAbandoned() {
    var session = session();
    var id = session.workspace().designs().getFirst().id();
    session.markSaved(java.nio.file.Path.of("test.efx"));

    assertTrue(session.execute(
        new UpdateEnclosureVolumeCommand(id, supplied(Volume.litres("40")))));
    assertTrue(session.undo());
    assertFalse(session.dirty());
    assertTrue(session.execute(
        new UpdateEnclosureVolumeCommand(id, supplied(Volume.litres("50")))));
    assertTrue(session.dirty());
    assertFalse(session.canRedo());
    assertTrue(session.undo());
    assertFalse(session.dirty());
  }


  @Test
  void independentlyReconstructedNestedDesignHasValueEquality() {
    var original = session().workspace().designs().getFirst();
    var speaker = original.loudspeaker();
    var vented = (VentedEnclosure) speaker.enclosure();
    var originalPort = vented.port();

    var duplicatePort = new Port(
        new CircularPortGeometry(supplied(Length.millimetres("90"))),
        originalPort.length(), originalPort.inlet(), originalPort.outlet());
    var duplicateEnclosure = new VentedEnclosure(
        vented.netVolume(), vented.losses(), vented.tuning(), duplicatePort, vented.qp());
    var duplicateSpeaker = new org.enclosurefx.domain.loudspeaker.Loudspeaker(
        speaker.name(), duplicateEnclosure, speaker.driver(), speaker.driverConfiguration());
    var duplicate = new org.enclosurefx.domain.loudspeaker.LoudspeakerDesign(
        original.id(), duplicateSpeaker, original.signal(), java.util.List.copyOf(original.filters()));

    assertTrue(original != duplicate);
    assertTrue(originalPort != duplicatePort);
    assertEquals(original, duplicate);
    assertEquals(original.hashCode(), duplicate.hashCode());

    var changedPort = duplicatePort.withGeometry(
        new CircularPortGeometry(supplied(Length.millimetres("91"))));
    var changedDesign = duplicate.withLoudspeaker(
        duplicateSpeaker.withEnclosure(duplicateEnclosure.withPort(changedPort)));
    assertNotEquals(original, changedDesign);
  }

  @Test
  void savepointDetectsNestedPortChangeAndRestoration() {
    var session = session();
    var id = session.workspace().designs().getFirst().id();
    session.markSaved(java.nio.file.Path.of("test.efx"));

    assertTrue(session.execute(
        new UpdatePortDiameterCommand(id, supplied(Length.millimetres("91")))));
    assertTrue(session.dirty());
    assertTrue(session.undo());
    assertFalse(session.dirty());
    assertTrue(session.redo());
    assertTrue(session.dirty());
    assertTrue(session.execute(
        new UpdatePortDiameterCommand(id, supplied(Length.millimetres("90")))));
    assertFalse(session.dirty());
  }

  @Test
  void savedContentCanBeRestoredAfterItsRevisionIsEvicted() {
    var session = session();
    var id = session.workspace().designs().getFirst().id();
    session.markSaved(java.nio.file.Path.of("test.efx"));

    // Defaults retain 101 snapshots, hence at most 100 Undo operations.
    for (int i = 1; i <= 110; i++) {
      assertTrue(session.execute(new UpdateEnclosureVolumeCommand(
          id, supplied(Volume.litres(Integer.toString(30 + i))))));
    }
    assertTrue(session.dirty());
    for (int i = 0; i < 100; i++) {
      assertTrue(session.undo());
    }
    assertFalse(session.canUndo());
    assertTrue(session.dirty()); // Saved revision has been evicted.

    // Equality with saved content still clears dirty without the saved history entry.
    assertTrue(session.execute(
        new UpdateEnclosureVolumeCommand(id, supplied(Volume.litres("30")))));
    assertFalse(session.dirty());
    assertFalse(session.canRedo());
  }
}
