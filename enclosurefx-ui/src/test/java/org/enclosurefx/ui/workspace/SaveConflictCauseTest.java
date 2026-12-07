package org.enclosurefx.ui.workspace;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.FileAlreadyExistsException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import org.enclosurefx.platform.filesystem.FileConflictException;
import org.enclosurefx.serialization.v1.WorkspaceSerializationException;
import org.junit.jupiter.api.Test;

final class SaveConflictCauseTest {
  @Test
  void findsConflictWhenNestedCauseIsAlreadyExistsException() {
    var path = Path.of("new.enclosurefx");
    var failure = new WorkspaceSerializationException("save failed",
        new FileConflictException(path, "already exists",
            new FileAlreadyExistsException(path.toString())));
    assertTrue(SaveConflictCause.containsConflict(failure));
  }

  @Test
  void findsConflictWhenNestedCauseIsNoSuchFileException() {
    var path = Path.of("missing.enclosurefx");
    var failure = new WorkspaceSerializationException("save failed",
        new FileConflictException(path, "disappeared",
            new NoSuchFileException(path.toString())));
    assertTrue(SaveConflictCause.containsConflict(failure));
  }

  @Test
  void distinguishesOrdinaryIoErrorsFromFileConflicts() {
    assertFalse(SaveConflictCause.containsConflict(
        new WorkspaceSerializationException("disk full", new java.io.IOException("no space"))));
  }

  @Test
  void handlesCyclicCauseChains() {
    var first = new RuntimeException("first");
    var second = new RuntimeException("second");
    first.initCause(second);
    second.initCause(first);
    assertFalse(SaveConflictCause.containsConflict(first));
  }
}
