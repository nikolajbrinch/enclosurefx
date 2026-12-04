package org.enclosurefx.ui.workspace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.enclosurefx.application.command.AddDesignCommand;
import org.enclosurefx.application.design.LoudspeakerDesignFactory;
import org.enclosurefx.application.workspace.WorkspaceSession;
import org.enclosurefx.platform.filesystem.FileConflictException;
import org.enclosurefx.platform.filesystem.FileVersion;
import org.enclosurefx.serialization.v1.WorkspaceSerializationException;
import org.enclosurefx.serialization.v1.WorkspaceSerializer;
import org.enclosurefx.workspace.Workspace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class WorkspaceSaveOperationTest {

  @TempDir
  Path directory;

  @Test
  void failedSaveAsKeepsPreviousPathAndDirtyWorkspace() throws IOException {
    var oldPath = directory.resolve("old.enclosurefx");
    var newPath = directory.resolve("new.enclosurefx");
    var session = dirtySession(oldPath);
    var before = session.workspace();
    var version = FileVersion.capture(newPath);

    var failure = new WorkspaceSerializationException("disk full");
    assertSame(failure, assertThrows(WorkspaceSerializationException.class,
        () -> WorkspaceSaveOperation.saveIfUnchanged(
            session, newPath, before.withName("New"), new StubSerializer() {
              @Override
              public void writeIfUnchanged(Path path, Workspace workspace, FileVersion expected) {
                throw failure;
              }
            }, version)));

    assertTrue(session.dirty());
    assertEquals(oldPath, session.path().orElseThrow());
    assertSame(before, session.workspace());
    assertFalse(Files.exists(newPath));
  }

  @Test
  void successfulSaveAsUpdatesPathAndSavepointOnlyAfterWriting() throws IOException {
    var oldPath = directory.resolve("old.enclosurefx");
    var newPath = directory.resolve("new.enclosurefx");
    var session = dirtySession(oldPath);
    var renamed = session.workspace().withName("New");
    var expected = FileVersion.capture(newPath);

    var persisted = WorkspaceSaveOperation.saveIfUnchanged(session, newPath, renamed,
        new StubSerializer() {
          @Override
          public void writeIfUnchanged(Path path, Workspace workspace, FileVersion snapshot) {
            assertEquals(newPath, path);
            assertSame(expected, snapshot);
            assertSame(renamed, workspace);
            assertTrue(session.dirty(), "Savepoint must not advance before write succeeds");
            assertEquals(oldPath, session.path().orElseThrow());
            try {
              Files.writeString(path, "serialized workspace");
            } catch (IOException failure) {
              throw new RuntimeException(failure);
            }
          }
        }, expected);

    assertTrue(persisted.exists());
    assertEquals(FileVersion.capture(newPath), persisted);
    assertFalse(session.dirty());
    assertEquals(newPath, session.path().orElseThrow());
    assertEquals("New", session.workspace().name());
  }

  @Test
  void conditionalSaveConflictPreservesSessionAndSavepoint() throws IOException {
    var oldPath = directory.resolve("old.enclosurefx");
    var newPath = directory.resolve("new.enclosurefx");
    var session = dirtySession(oldPath);
    var before = session.workspace();
    var version = FileVersion.capture(newPath);

    var failure = new WorkspaceSerializationException("conflict",
        new FileConflictException(newPath, "created by another process"));
    assertSame(failure, assertThrows(WorkspaceSerializationException.class,
        () -> WorkspaceSaveOperation.saveIfUnchanged(
            session, newPath, before.withName("New"), new StubSerializer() {
              @Override
              public void writeIfUnchanged(Path path, Workspace workspace, FileVersion expected) {
                assertSame(version, expected);
                throw failure;
              }
            }, version)));

    assertTrue(session.dirty());
    assertEquals(oldPath, session.path().orElseThrow());
    assertSame(before, session.workspace());
  }

  private abstract static class StubSerializer implements WorkspaceSerializer {
    @Override
    public Workspace read(Path path) {
      throw new UnsupportedOperationException();
    }

    @Override
    public void write(Path path, Workspace workspace) {
      throw new AssertionError("The UI must use conditional saves only");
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
