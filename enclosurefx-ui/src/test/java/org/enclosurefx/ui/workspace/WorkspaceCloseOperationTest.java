package org.enclosurefx.ui.workspace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import org.enclosurefx.application.command.AddDesignCommand;
import org.enclosurefx.application.design.LoudspeakerDesignFactory;
import org.enclosurefx.application.workspace.WorkspaceSession;
import org.enclosurefx.workspace.Workspace;
import org.junit.jupiter.api.Test;

final class WorkspaceCloseOperationTest {
  @Test
  void failedSavePreventsCloseAndPreservesDirtySession() {
    var session = dirtySession();
    var prompts = new AtomicInteger();
    var saves = new AtomicInteger();

    assertFalse(WorkspaceCloseOperation.canClose(session, () -> {
      prompts.incrementAndGet();
      return SaveChangesResult.SAVE;
    }, () -> {
      saves.incrementAndGet();
      return false;
    }));

    assertEquals(1, prompts.get());
    assertEquals(1, saves.get());
    assertTrue(session.dirty());
    assertEquals(Path.of("original.enclosurefx"), session.path().orElseThrow());
  }

  @Test
  void successfulSaveAllowsCloseOnlyWhenSessionIsClean() {
    var session = dirtySession();
    assertFalse(WorkspaceCloseOperation.canClose(session,
        () -> SaveChangesResult.SAVE, () -> true),
        "A reported successful write is not enough if the workspace is still dirty");

    assertTrue(WorkspaceCloseOperation.canClose(session,
        () -> SaveChangesResult.SAVE, () -> {
          session.markSaved(Path.of("new.enclosurefx"));
          return true;
        }));
    assertFalse(session.dirty());
    assertEquals(Path.of("new.enclosurefx"), session.path().orElseThrow());
  }

  @Test
  void cancelPreventsCloseWithoutSaving() {
    var session = dirtySession();
    assertFalse(WorkspaceCloseOperation.canClose(session,
        () -> SaveChangesResult.CANCEL,
        () -> { throw new AssertionError("Must not save after cancel"); }));
    assertTrue(session.dirty());
  }

  @Test
  void discardAllowsCloseWithoutSaving() {
    var session = dirtySession();
    assertTrue(WorkspaceCloseOperation.canClose(session,
        () -> SaveChangesResult.DISCARD,
        () -> { throw new AssertionError("Must not save after discard"); }));
    assertTrue(session.dirty());
  }

  @Test
  void cleanSessionClosesWithoutPromptOrSave() {
    var session = WorkspaceSession.open(Workspace.create("Original"),
        Path.of("original.enclosurefx"));
    assertTrue(WorkspaceCloseOperation.canClose(session,
        () -> { throw new AssertionError("Must not prompt clean workspace"); },
        () -> { throw new AssertionError("Must not save clean workspace"); }));
  }

  private static WorkspaceSession dirtySession() {
    var session = WorkspaceSession.open(Workspace.create("Original"),
        Path.of("original.enclosurefx"));
    assertTrue(session.execute(new AddDesignCommand(
        LoudspeakerDesignFactory.create("Speaker"))));
    return session;
  }
}
