package org.enclosurefx.application.workspace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.application.design.LoudspeakerDesignFactory;
import org.enclosurefx.workspace.Workspace;
import org.enclosurefx.application.command.UpdateDesignNameCommand;
import org.enclosurefx.application.command.AddDesignCommand;
import org.enclosurefx.application.command.RemoveDesignCommand;
import org.enclosurefx.application.command.ChangeEnclosureTypeCommand;
import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.application.design.DesignDefaults;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import org.enclosurefx.domain.quantity.Frequency;
import java.util.Optional;
import org.enclosurefx.application.command.AddFilterCommand;
import org.enclosurefx.application.command.SetFilterEnabledCommand;
import org.junit.jupiter.api.Test;

class WorkspaceSessionCommandTest {

  @Test
  void switchingBackToCombinedRefreshesCalculatedQbAndUndoRestoresThePreviousValue() {
    var workspace = Workspace.create("Qb refresh");
    var design = LoudspeakerDesignFactory.create("Speaker");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);
    var id = design.id();

    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateEnclosureLossModeCommand(
        id, org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED)));
    var first = session.workspace().designs().getFirst().loudspeaker().enclosure().losses();
    assertTrue(first.qb() instanceof org.enclosurefx.domain.parameter.CalculatedValue<?>);

    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateEnclosureLossModeCommand(
        id, org.enclosurefx.domain.enclosure.EnclosureLossMode.DETAILED)));
    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateQlCommand(
        id, supplied(org.enclosurefx.domain.quantity.QFactor.of("20")))));
    var beforeSecondSwitch = session.workspace().designs().getFirst().loudspeaker().enclosure().losses();
    var expected = beforeSecondSwitch.detailedEquivalentQb(
        org.enclosurefx.domain.parameter.Parameters.missing()).orElseThrow();

    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateEnclosureLossModeCommand(
        id, org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED)));
    var refreshed = session.workspace().designs().getFirst().loudspeaker().enclosure().losses();
    assertTrue(refreshed.qb() instanceof org.enclosurefx.domain.parameter.CalculatedValue<?>);
    assertEquals(expected, refreshed.qb().value());
    assertFalse(refreshed.qb().equals(first.qb()));

    assertTrue(session.undo());
    assertEquals(beforeSecondSwitch,
        session.workspace().designs().getFirst().loudspeaker().enclosure().losses());
    assertTrue(session.redo());
    assertEquals(refreshed,
        session.workspace().designs().getFirst().loudspeaker().enclosure().losses());
  }

  @Test
  void explicitlySuppliedQbSurvivesModeSwitchAndDetailedQChanges() {
    var workspace = Workspace.create("Supplied Qb");
    var design = LoudspeakerDesignFactory.create("Speaker");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);
    var id = design.id();
    var suppliedQb = supplied(org.enclosurefx.domain.quantity.QFactor.of("9"));

    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateQbCommand(id, suppliedQb)));
    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateEnclosureLossModeCommand(
        id, org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED)));
    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateEnclosureLossModeCommand(
        id, org.enclosurefx.domain.enclosure.EnclosureLossMode.DETAILED)));
    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateQlCommand(
        id, supplied(org.enclosurefx.domain.quantity.QFactor.of("20")))));
    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateEnclosureLossModeCommand(
        id, org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED)));

    var losses = session.workspace().designs().getFirst().loudspeaker().enclosure().losses();
    assertEquals(suppliedQb, losses.qb());
    assertTrue(session.undo());
    assertEquals(suppliedQb,
        session.workspace().designs().getFirst().loudspeaker().enclosure().losses().qb());
  }

  @Test
  void undoAndRedoRestoreCalculatedImpossiblePortLengthAndValidLength() {
    var workspace = Workspace.create("Tuning history");
    var original = LoudspeakerDesignFactory.create("Speaker");
    var sealed = (SealedEnclosure) original.loudspeaker().enclosure();
    var vented = new VentedEnclosure(
        supplied(org.enclosurefx.domain.quantity.Volume.litres("60")),
        sealed.losses(),
        org.enclosurefx.domain.parameter.Parameters.missing(),
        Port.emptyCircular().withGeometry(
            new org.enclosurefx.domain.port.CircularPortGeometry(
                supplied(org.enclosurefx.domain.quantity.Length.millimetres("100")))),
        DesignDefaults.qp());
    var design = original.withLoudspeaker(
        original.loudspeaker().withEnclosure(vented));
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateTuningCommand(
        design.id(), supplied(Frequency.hertz("35")))));
    var valid = ((VentedEnclosure) session.workspace().designs().getFirst()
        .loudspeaker().enclosure()).port().length();
    assertTrue(org.enclosurefx.test.math.TestMath.EVALUATOR.apply(
        valid.value().metres()).signum() > 0);

    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateTuningCommand(
        design.id(), supplied(Frequency.hertz("180")))));
    var invalid = ((VentedEnclosure) session.workspace().designs().getFirst()
        .loudspeaker().enclosure()).port().length();
    assertTrue(org.enclosurefx.test.math.TestMath.EVALUATOR.apply(
        invalid.value().metres()).signum() < 0);

    assertTrue(session.undo());
    assertEquals(valid, ((VentedEnclosure) session.workspace().designs().getFirst()
        .loudspeaker().enclosure()).port().length());
    assertTrue(session.redo());
    assertEquals(invalid, ((VentedEnclosure) session.workspace().designs().getFirst()
        .loudspeaker().enclosure()).port().length());
  }

  @Test
  void firstCombinedModeSwitchSeedsEquivalentQbAsCalculatedAndIsOneUndoStep() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    var id = design.id();
    var originalLosses = design.loudspeaker().enclosure().losses();
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    var calculated = originalLosses.detailedEquivalentQb(
        org.enclosurefx.domain.parameter.Parameters.missing());
    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateEnclosureLossModeCommand(
        id, org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED)));
    var combined = session.workspace().designs().getFirst().loudspeaker().enclosure().losses();
    assertEquals(org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED, combined.mode());
    assertEquals(calculated, combined.qb().optional());
    if (calculated.isPresent()) {
      assertTrue(combined.qb() instanceof org.enclosurefx.domain.parameter.CalculatedValue<?>);
    }
    assertEquals(originalLosses.qa(), combined.qa());
    assertEquals(originalLosses.ql(), combined.ql());
    assertTrue(session.undo());
    assertEquals(originalLosses,
        session.workspace().designs().getFirst().loudspeaker().enclosure().losses());
  }

  @Test
  void combinedModeSwitchFromInvalidLegacyLossesRemainsEditable() {
    var workspace = Workspace.create("Legacy");
    var design = LoudspeakerDesignFactory.create("Speaker");
    var id = design.id();
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateQaCommand(
        id, supplied(org.enclosurefx.domain.quantity.QFactor.of("0")))));
    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateEnclosureLossModeCommand(
        id, org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED)));

    var losses = session.workspace().designs().getFirst().loudspeaker().enclosure().losses();
    assertEquals(org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED, losses.mode());
    assertTrue(losses.qb().optional().isEmpty());
    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateQbCommand(
        id, supplied(org.enclosurefx.domain.quantity.QFactor.of("7")))));
    assertEquals(org.enclosurefx.domain.quantity.QFactor.of("7"),
        session.workspace().designs().getFirst().loudspeaker().enclosure().losses().effectiveQl().value());
  }

  @Test
  void firstCombinedModeSwitchSeedsQbWithoutLosingDetailedInputs() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);
    var originalLosses = design.loudspeaker().enclosure().losses();
    var expectedEquivalent = originalLosses.detailedEquivalentQb(
        org.enclosurefx.domain.parameter.Parameters.missing());

    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateEnclosureLossModeCommand(
        design.id(), org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED)));
    var combined = session.workspace().designs().getFirst().loudspeaker().enclosure().losses();
    assertEquals(org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED, combined.mode());
    assertEquals(originalLosses.qa(), combined.qa());
    assertEquals(originalLosses.ql(), combined.ql());
    assertEquals(expectedEquivalent, combined.qb().optional());

    assertTrue(session.undo());
    assertEquals(originalLosses,
        session.workspace().designs().getFirst().loudspeaker().enclosure().losses());
  }

  @Test
  void qBAndLossModeAreUndoableWithoutOverwritingDetailedLosses() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);
    var id = design.id();
    var before = session.workspace().designs().getFirst().loudspeaker().enclosure().losses();

    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateQbCommand(
        id, supplied(org.enclosurefx.domain.quantity.QFactor.of("7")))));
    assertTrue(session.execute(new org.enclosurefx.application.command.UpdateEnclosureLossModeCommand(
        id, org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED)));

    var combined = session.workspace().designs().getFirst().loudspeaker().enclosure().losses();
    assertEquals(org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED, combined.mode());
    assertEquals(org.enclosurefx.domain.quantity.QFactor.of("7"), combined.qb().value());
    assertEquals(before.qa(), combined.qa());
    assertEquals(before.ql(), combined.ql());
    assertEquals("change_loss_mode", session.undoDescriptionKey().orElseThrow());

    assertTrue(session.undo());
    assertEquals(org.enclosurefx.domain.enclosure.EnclosureLossMode.DETAILED,
        session.workspace().designs().getFirst().loudspeaker().enclosure().losses().mode());
    assertTrue(session.undo());
    assertEquals(before,
        session.workspace().designs().getFirst().loudspeaker().enclosure().losses());
    assertTrue(session.redo());
    assertTrue(session.redo());
    assertEquals(combined, session.workspace().designs().getFirst().loudspeaker().enclosure().losses());
  }

  @Test
  void unchangedUpdateDoesNotMarkWorkspaceDirty() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Original");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    var changed = session.execute(new UpdateDesignNameCommand(design.id(), "Original"));

    assertFalse(changed);
    assertFalse(session.dirty());
    assertEquals(design, session.workspace().designs().getFirst());
  }

  @Test
  void changedUpdateMarksWorkspaceDirty() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Original");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    var changed = session.execute(new UpdateDesignNameCommand(design.id(), "Updated"));

    assertTrue(changed);
    assertTrue(session.dirty());
    assertEquals("Updated", session.workspace().designs().getFirst().loudspeaker().name());
  }

  @Test
  void addingDesignIsAnAtomicWorkspaceChange() {
    var workspace = Workspace.create("Test");
    var session = WorkspaceSession.create(workspace);
    var design = LoudspeakerDesignFactory.create("New");

    assertTrue(session.execute(new AddDesignCommand(design)));
    assertEquals(java.util.List.of(design), session.workspace().designs());
    assertTrue(session.dirty());
    assertEquals(workspace.id(), session.workspace().id());
  }

  @Test
  void aNoOpKeepsTheExistingWorkspaceInstance() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Original");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    assertFalse(session.execute(new UpdateDesignNameCommand(design.id(), "Original")));
    assertSame(workspace, session.workspace());
  }

  @Test
  void filterChangesAreNoOpsWhenTheValueIsUnchanged() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Original");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);
    var filter = new org.enclosurefx.domain.filter.FilterEntry(
        org.enclosurefx.domain.filter.FilterId.create(),
        new org.enclosurefx.domain.filter.LinkwitzRileyFilter(
            org.enclosurefx.domain.filter.FilterPass.HIGH,
            org.enclosurefx.domain.filter.FilterOrder.of(4),
            org.enclosurefx.domain.quantity.Frequency.hertz("47")), true);

    assertTrue(session.execute(new AddFilterCommand(design.id(), filter)));
    session.markSaved(java.nio.file.Path.of("test.efx"));
    assertFalse(session.execute(new SetFilterEnabledCommand(design.id(), filter.id(), true)));
    assertFalse(session.dirty());
    assertTrue(session.execute(new SetFilterEnabledCommand(design.id(), filter.id(), false)));
    assertTrue(session.dirty());
  }


  @Test
  void enclosureTypeChangeIsAtomicAndRepeatedSelectionIsNoOp() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    assertFalse(session.execute(new ChangeEnclosureTypeCommand(
        design.id(), ChangeEnclosureTypeCommand.Type.SEALED)));
    assertTrue(session.workspace().designs().getFirst().loudspeaker().enclosure()
        instanceof SealedEnclosure);
    assertTrue(session.execute(new ChangeEnclosureTypeCommand(
        design.id(), ChangeEnclosureTypeCommand.Type.VENTED)));
    assertTrue(session.workspace().designs().getFirst().loudspeaker().enclosure()
        instanceof VentedEnclosure);
  }
  @Test
  void restoresEditorHeldVentedConfigurationAfterSwitchingToSealed() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    var sealed = (SealedEnclosure) design.loudspeaker().enclosure();
    var vented = new VentedEnclosure(sealed.netVolume(), sealed.losses(),
        supplied(Frequency.hertz("62")), Port.emptyRectangular(), DesignDefaults.qp());
    design = design.withLoudspeaker(design.loudspeaker().withEnclosure(vented));
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    assertTrue(session.execute(new ChangeEnclosureTypeCommand(
        design.id(), ChangeEnclosureTypeCommand.Type.SEALED)));
    assertTrue(session.execute(new ChangeEnclosureTypeCommand(
        design.id(), ChangeEnclosureTypeCommand.Type.VENTED, Optional.of(vented))));
    var restored = session.workspace().designs().getFirst().loudspeaker().enclosure();
    assertEquals(vented, restored);
  }

  @Test
  void removingActiveDesignUpdatesSelectionAndCheckedIdsInOneCommand() {
    var workspace = Workspace.create("Test");
    var first = LoudspeakerDesignFactory.create("First");
    var middle = LoudspeakerDesignFactory.create("Middle");
    var last = LoudspeakerDesignFactory.create("Last");
    workspace.addDesign(first);
    workspace.addDesign(middle);
    workspace.addDesign(last);
    workspace = workspace.withState(workspace.state().withDesignSelection(
        middle.id(), java.util.Set.of(first.id(), middle.id(), last.id())));
    var session = WorkspaceSession.create(workspace);

    assertTrue(session.execute(new RemoveDesignCommand(middle.id())));
    assertEquals(java.util.List.of(first, last), session.workspace().designs());
    assertEquals(last.id(), session.state().activeDesignId());
    assertEquals(java.util.Set.of(first.id(), last.id()), session.state().checkedDesignIds());
    assertTrue(session.dirty());
  }

  @Test
  void removingOnlyDesignClearsSelection() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Only");
    workspace.addDesign(design);
    workspace = workspace.withState(workspace.state().withDesignSelection(
        design.id(), java.util.Set.of(design.id())));
    var session = WorkspaceSession.create(workspace);

    assertTrue(session.execute(new RemoveDesignCommand(design.id())));
    assertTrue(session.workspace().designs().isEmpty());
    assertEquals(null, session.state().activeDesignId());
    assertTrue(session.state().checkedDesignIds().isEmpty());
  }

  @Test
  void removingUnknownDesignIsNoOp() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Original");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    assertFalse(session.execute(new RemoveDesignCommand(
        LoudspeakerDesignFactory.create("Unknown").id())));
    assertSame(workspace, session.workspace());
    assertFalse(session.dirty());
  }

  @Test
  void removingInactiveDesignPreservesActiveSelection() {
    var workspace = Workspace.create("Test");
    var first = LoudspeakerDesignFactory.create("First");
    var second = LoudspeakerDesignFactory.create("Second");
    workspace.addDesign(first);
    workspace.addDesign(second);
    workspace = workspace.withState(workspace.state().withDesignSelection(
        first.id(), java.util.Set.of(second.id())));
    var session = WorkspaceSession.create(workspace);

    assertTrue(session.execute(new RemoveDesignCommand(second.id())));
    assertEquals(first.id(), session.state().activeDesignId());
    assertTrue(session.state().checkedDesignIds().isEmpty());
  }

  @Test
  void undoAndRedoRestoreDesignsAcrossCommands() {
    var workspace = Workspace.create("Test");
    var first = LoudspeakerDesignFactory.create("First");
    var second = LoudspeakerDesignFactory.create("Second");
    workspace.addDesign(first);
    var session = WorkspaceSession.create(workspace);

    assertTrue(session.execute(new UpdateDesignNameCommand(first.id(), "Renamed")));
    assertTrue(session.execute(new AddDesignCommand(second)));
    assertTrue(session.execute(new RemoveDesignCommand(first.id())));
    assertEquals(java.util.List.of(second), session.workspace().designs());

    assertTrue(session.undo());
    assertEquals(2, session.workspace().designs().size());
    assertEquals("Renamed", session.workspace().designs().getFirst().loudspeaker().name());

    assertTrue(session.undo());
    assertEquals(1, session.workspace().designs().size());

    assertTrue(session.undo());
    assertEquals(java.util.List.of(first), session.workspace().designs());
    assertFalse(session.canUndo());

    assertTrue(session.redo());
    assertEquals("Renamed", session.workspace().designs().getFirst().loudspeaker().name());
    assertTrue(session.redo());
    assertEquals(2, session.workspace().designs().size());
    assertTrue(session.redo());
    assertEquals(java.util.List.of(second), session.workspace().designs());
    assertFalse(session.canRedo());
  }

  @Test
  void undoDoesNotReplaceCurrentWorkspacePreferencesOrSelection() {
    var workspace = Workspace.create("Test");
    var first = LoudspeakerDesignFactory.create("First");
    var second = LoudspeakerDesignFactory.create("Second");
    workspace.addDesign(first);
    workspace.addDesign(second);
    var session = WorkspaceSession.create(workspace);
    session.execute(new RemoveDesignCommand(second.id()));
    var currentState = session.state();
    session.updateState(currentState.withDesignSelection(first.id(), java.util.Set.of(first.id())));

    assertTrue(session.undo());
    assertEquals(java.util.List.of(first, second), session.workspace().designs());
    assertEquals(first.id(), session.state().activeDesignId());
    assertEquals(java.util.Set.of(first.id()), session.state().checkedDesignIds());
  }

  @Test
  void noOpCommandDoesNotAdvanceHistoryOrClearRedo() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Original");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);
    session.execute(new UpdateDesignNameCommand(design.id(), "Changed"));
    session.undo();
    assertTrue(session.canRedo());

    assertFalse(session.execute(new UpdateDesignNameCommand(design.id(), "Original")));
    assertTrue(session.canRedo());

    assertTrue(session.execute(new UpdateDesignNameCommand(design.id(), "Branched")));
    assertFalse(session.canRedo());
    assertTrue(session.undo());
    assertEquals("Original", session.workspace().designs().getFirst().loudspeaker().name());
  }

  @Test
  void redoDescriptionTracksNextActionAndClearsOnNewEdit() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Original");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    assertTrue(session.execute(new UpdateDesignNameCommand(design.id(), "First")));
    assertTrue(session.execute(new UpdateDesignNameCommand(design.id(), "Second")));
    assertEquals("rename_design", session.undoDescriptionKey().orElseThrow());

    assertTrue(session.undo());
    assertEquals("rename_design", session.redoDescriptionKey().orElseThrow());
    assertTrue(session.undo());
    assertEquals("rename_design", session.redoDescriptionKey().orElseThrow());

    assertTrue(session.execute(new UpdateDesignNameCommand(design.id(), "Different")));
    assertFalse(session.canRedo());
    assertTrue(session.redoDescriptionKey().isEmpty());
  }


  @Test
  void designAppearanceCommandsRoundTripThroughHistoryAndSavepoint() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);
    int initialColour = session.state().colourSlotFor(design.id()).palettePosition();
    int newColour = (initialColour + 1) % 16;

    assertTrue(session.execute(new org.enclosurefx.application.command.SetDesignColourCommand(
        design.id(), org.enclosurefx.workspace.graph.DesignColourSlot.fromLegacyIndex(newColour))));
    assertTrue(session.dirty());
    assertEquals("change_design_colour", session.undoDescriptionKey().orElseThrow());

    assertTrue(session.undo());
    assertEquals(initialColour, session.state().colourSlotFor(design.id()).palettePosition());
    assertFalse(session.dirty());

    assertTrue(session.redo());
    assertEquals(newColour, session.state().colourSlotFor(design.id()).palettePosition());
    assertTrue(session.dirty());
    session.markSaved(java.nio.file.Path.of("speaker.efx"));
    assertFalse(session.dirty());

    assertTrue(session.undo());
    assertTrue(session.dirty());
    assertTrue(session.redo());
    assertFalse(session.dirty());

    assertTrue(session.execute(new org.enclosurefx.application.command.SetDesignLineStyleCommand(
        design.id(), org.enclosurefx.workspace.graph.DesignLineStyle.DOTTED)));
    assertEquals(org.enclosurefx.workspace.graph.DesignLineStyle.DOTTED, session.state().lineStyleFor(design.id()));
    assertTrue(session.undo());
    assertEquals(org.enclosurefx.workspace.graph.DesignLineStyle.SOLID, session.state().lineStyleFor(design.id()));
    assertFalse(session.dirty());
  }

  @Test
  void changingGraphSlotIsUndoableAndRestoresCleanSavepoint() {
    var session = WorkspaceSession.create(Workspace.create("Test"));
    var initial = session.state().graphTypes().getFirst();
    var alternate = java.util.Arrays.stream(org.enclosurefx.workspace.graph.GraphType.values())
        .filter(type -> type != initial).findFirst().orElseThrow();

    assertTrue(session.execute(new org.enclosurefx.application.command.SetGraphTypeCommand(0, alternate)));
    assertEquals(alternate, session.state().graphTypes().getFirst());
    assertTrue(session.dirty());
    assertEquals("change_graph_type", session.undoDescriptionKey().orElseThrow());

    assertTrue(session.undo());
    assertEquals(initial, session.state().graphTypes().getFirst());
    assertFalse(session.dirty());

    assertTrue(session.redo());
    assertEquals(alternate, session.state().graphTypes().getFirst());
    assertTrue(session.dirty());
  }

  @Test
  void nonHistoryWindowAndSelectionChangesSurviveUndo() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);
    int nextColour = (session.state().colourSlotFor(design.id()).palettePosition() + 1) % 16;

    assertTrue(session.execute(new org.enclosurefx.application.command.SetDesignColourCommand(
        design.id(), org.enclosurefx.workspace.graph.DesignColourSlot.fromLegacyIndex(nextColour))));
    var bounds = new org.enclosurefx.workspace.WindowBounds(20, 30, 900, 600);
    assertTrue(session.execute(new org.enclosurefx.application.command.SetWindowBoundsCommand(bounds)));
    assertTrue(session.execute(new org.enclosurefx.application.command.SetDesignSelectionCommand(
        design.id(), java.util.Set.of(design.id()))));
    assertEquals("change_design_colour", session.undoDescriptionKey().orElseThrow());

    assertTrue(session.undo());
    assertEquals(bounds, session.state().windowBounds());
    assertEquals(design.id(), session.state().activeDesignId());
    assertEquals(java.util.Set.of(design.id()), session.state().checkedDesignIds());
    assertTrue(session.dirty()); // selection remains changed; window bounds alone are not dirty
    assertTrue(session.redo());
    assertEquals(bounds, session.state().windowBounds());
  }

  @Test
  void undoPreservesNullActiveSelectionAndReturnsToSavepoint() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    assertEquals(null, session.state().activeDesignId());
    assertFalse(session.dirty());

    assertTrue(session.execute(new org.enclosurefx.application.command.SetGraphTypeCommand(
        0, org.enclosurefx.workspace.graph.GraphType.IMPEDANCE)));
    assertTrue(session.dirty());

    assertTrue(session.undo());
    assertEquals(null, session.state().activeDesignId());
    assertFalse(session.dirty());

    assertTrue(session.redo());
    assertEquals(null, session.state().activeDesignId());
    assertTrue(session.dirty());
  }

  @Test
  void savepointUsesWorkspaceValuesWithoutDependingOnSerializationPackages() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);
    assertFalse(session.dirty());

    assertTrue(session.execute(new org.enclosurefx.application.command.SetGraphTypeCommand(
        0, org.enclosurefx.workspace.graph.GraphType.IMPEDANCE)));
    assertTrue(session.dirty());
    assertTrue(session.undo());
    assertFalse(session.dirty());

    var bounds = new org.enclosurefx.workspace.WindowBounds(10, 20, 800, 600);
    assertTrue(session.execute(new org.enclosurefx.application.command.SetWindowBoundsCommand(bounds)));
    assertFalse(session.dirty());
    session.markSaved(java.nio.file.Path.of("test.efx"));
    assertFalse(session.dirty());

    assertTrue(session.execute(new org.enclosurefx.application.command.SetWindowBoundsCommand(
        new org.enclosurefx.workspace.WindowBounds(20, 20, 800, 600))));
    assertFalse(session.dirty());
    assertTrue(session.execute(new org.enclosurefx.application.command.SetWindowBoundsCommand(bounds)));
    assertFalse(session.dirty());
  }


  @Test
  void graphMatrixIsNotUndoableAndSurvivesDesignUndoRedo() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Original");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    assertTrue(session.execute(new org.enclosurefx.application.command.SetGraphMatrixCommand(
        org.enclosurefx.workspace.graph.GraphMatrix.FOUR_BY_TWO)));
    assertFalse(session.canUndo());
    assertFalse(session.dirty());
    assertEquals(org.enclosurefx.workspace.graph.GraphMatrix.FOUR_BY_TWO,
        session.state().graphMatrix());

    assertTrue(session.execute(new UpdateDesignNameCommand(design.id(), "Changed")));
    assertTrue(session.undo());
    assertFalse(session.dirty());
    assertEquals(org.enclosurefx.workspace.graph.GraphMatrix.FOUR_BY_TWO,
        session.state().graphMatrix());
    assertTrue(session.redo());
    assertEquals(org.enclosurefx.workspace.graph.GraphMatrix.FOUR_BY_TWO,
        session.state().graphMatrix());
  }
  @Test
  void windowLayoutIsPersistedWithoutMaskingUnsavedContent() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Original");
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    assertTrue(session.execute(new org.enclosurefx.application.command.SetWindowBoundsCommand(
        new org.enclosurefx.workspace.WindowBounds(10, 20, 800, 600))));
    assertTrue(session.execute(new org.enclosurefx.application.command.SetGraphMatrixCommand(
        org.enclosurefx.workspace.graph.GraphMatrix.TWO_BY_ONE)));
    assertFalse(session.dirty());

    assertTrue(session.execute(new UpdateDesignNameCommand(design.id(), "Changed")));
    assertTrue(session.dirty());
    assertTrue(session.undo());
    assertFalse(session.dirty());
    assertEquals(org.enclosurefx.workspace.graph.GraphMatrix.TWO_BY_ONE,
        session.state().graphMatrix());
    assertEquals(new org.enclosurefx.workspace.WindowBounds(10, 20, 800, 600),
        session.state().windowBounds());
  }

}
