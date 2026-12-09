package org.enclosurefx.ui.workspace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.enclosurefx.platform.filesystem.FileConflictException;
import org.enclosurefx.serialization.v1.WorkspaceSerializationException;
import org.enclosurefx.serialization.v1.WorkspaceSerializer;
import org.enclosurefx.workspace.Workspace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class WorkspaceOpenOperationTest {

  @TempDir
  Path directory;

  @Test
  void readFailurePropagatesWithoutReturningAnOpenedWorkspace() throws IOException {
    var path = directory.resolve("corrupt.enclosurefx");
    Files.writeString(path, "invalid serialized data");
    var failure = new WorkspaceSerializationException("invalid workspace format");

    var actual = assertThrows(WorkspaceSerializationException.class,
        () -> WorkspaceOpenOperation.readAtVersion(path, new StubSerializer() {
          @Override
          public Workspace read(Path file) {
            throw failure;
          }
        }));

    assertEquals(failure, actual);
  }

  @Test
  void concurrentChangeIsRejectedBeforeWorkspaceIsExposed() throws IOException {
    var path = directory.resolve("changed.enclosurefx");
    Files.writeString(path, "original");

    var failure = assertThrows(FileConflictException.class,
        () -> WorkspaceOpenOperation.readAtVersion(path, new StubSerializer() {
          @Override
          public Workspace read(Path file) {
            try {
              Files.writeString(file, "changed to longer content");
            } catch (IOException exception) {
              throw new RuntimeException(exception);
            }
            return Workspace.create("Changed");
          }
        }));

    assertTrue(failure.getMessage().contains("changed")
        || failure.getMessage().contains(path.toString()));
  }

  @Test
  void missingWorkspaceIsRejectedBeforeDeserialization() {
    var path = directory.resolve("missing.enclosurefx");

    assertThrows(FileConflictException.class,
        () -> WorkspaceOpenOperation.readAtVersion(path, new StubSerializer() {
          @Override
          public Workspace read(Path file) {
            throw new AssertionError("Missing workspace should not be read");
          }
        }));
  }

  @Test
  void successfulReadReturnsTheVerifiedDiskVersion() throws IOException {
    var path = directory.resolve("valid.enclosurefx");
    Files.writeString(path, "stable");
    var expected = Workspace.create("Stable");

    var opened = WorkspaceOpenOperation.readAtVersion(path, new StubSerializer() {
      @Override
      public Workspace read(Path file) {
        assertEquals(path, file);
        return expected;
      }
    });

    assertEquals(expected, opened.workspace());
    assertTrue(opened.version().exists());
  }

  private abstract static class StubSerializer implements WorkspaceSerializer {
    @Override
    public void write(Path path, Workspace workspace) {
      throw new AssertionError("Read tests must not save workspaces");
    }
  }
}
