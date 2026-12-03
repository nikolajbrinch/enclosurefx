package org.enclosurefx.ui.workspace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.enclosurefx.application.command.AddDesignCommand;
import org.enclosurefx.application.design.LoudspeakerDesignFactory;
import org.enclosurefx.application.workspace.WorkspaceSession;
import org.enclosurefx.serialization.v1.WorkspaceSerializationException;
import org.enclosurefx.workspace.Workspace;
import org.junit.jupiter.api.Test;

final class WorkspaceSaveOperationTest {

  @Test
  void failedSaveAsKeepsPreviousPathAndDirtyWorkspace() {
    var oldPath = Path.of("old.enclosurefx");
    var newPath = Path.of("new.enclosurefx");
    var session = dirtySession(oldPath);
    var before = session.workspace();

    var failure = new WorkspaceSerializationException("disk full");
    assertSame(failure, assertThrows(WorkspaceSerializationException.class,
        () -> WorkspaceSaveOperation.save(session, newPath, before.withName("New"), new StubSerializer() {
          @Override
          public void write(Path path, Workspace workspace) {
            throw failure;
          }
        })));

    assertTrue(session.dirty());
    assertEquals(oldPath, session.path().orElseThrow());
    assertSame(before, session.workspace());
  }

  @Test
  void successfulSaveAsUpdatesPathAndSavepointOnlyAfterWriting() {
    var oldPath = Path.of("old.enclosurefx");
    var newPath = Path.of("new.enclosurefx");
    var session = dirtySession(oldPath);
    var renamed = session.workspace().withName("New");

    WorkspaceSaveOperation.save(session, newPath, renamed, new StubSerializer() {
      @Override
      public void write(Path path, Workspace workspace) {
        assertEquals(newPath, path);
        assertSame(renamed, workspace);
        assertTrue(session.dirty(), "Savepoint must not advance before write succeeds");
        assertEquals(oldPath, session.path().orElseThrow());
      }
    });

    assertFalse(session.dirty());
    assertEquals(newPath, session.path().orElseThrow());
    assertEquals("New", session.workspace().name());
  }

  private abstract static class StubSerializer implements org.enclosurefx.serialization.v1.WorkspaceSerializer {
    @Override
    public Workspace read(Path path) {
      throw new UnsupportedOperationException();
    }
  }

  private static WorkspaceSession dirtySession(Path path) {
    var session = WorkspaceSession.open(Workspace.create("Original"), path);
    assertTrue(session.execute(new AddDesignCommand(
        LoudspeakerDesignFactory.create("Speaker"))));
    assertTrue(session.dirty());
    return session;
  }
}
