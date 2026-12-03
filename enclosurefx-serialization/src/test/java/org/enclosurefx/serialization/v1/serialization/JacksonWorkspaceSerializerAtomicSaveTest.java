package org.enclosurefx.serialization.v1.serialization;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.nio.file.Files;
import java.nio.file.Path;
import org.enclosurefx.platform.filesystem.FileVersion;
import org.enclosurefx.platform.filesystem.FileConflictException;
import org.enclosurefx.serialization.v1.WorkspaceSerializationException;
import org.enclosurefx.workspace.Workspace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class JacksonWorkspaceSerializerAtomicSaveTest {

  @TempDir
  Path directory;

  @Test
  void initialSaveIsReadableAndIncludesFormatAndVersion() throws Exception {
    var serializer = WorkspaceSerializerFactory.create();
    var destination = directory.resolve("project.enclosurefx");
    var workspace = Workspace.create("Original");

    serializer.write(destination, workspace);

    var saved = serializer.read(destination);
    assertEquals(workspace.id(), saved.id());
    assertEquals("Original", saved.name());

    var envelope = ObjectMapperFactory.create().readTree(destination.toFile());
    assertEquals("enclosurefx-workspace", envelope.get("format").asText());
    assertEquals(1, envelope.get("version").asInt());
    assertNoTemporaryFiles();
  }

  @Test
  void secondSaveReplacesCompleteDocumentAndRemainsReadable() throws Exception {
    var serializer = WorkspaceSerializerFactory.create();
    var destination = directory.resolve("project.enclosurefx");
    var original = Workspace.create("Original");
    serializer.write(destination, original);

    serializer.write(destination, original.withName("Updated"));

    var saved = serializer.read(destination);
    assertEquals(original.id(), saved.id());
    assertEquals("Updated", saved.name());
    assertNoTemporaryFiles();
  }

  @Test
  void conditionalSaveRejectsChangedDestinationWithoutOverwritingIt() throws Exception {
    var serializer = WorkspaceSerializerFactory.create();
    var destination = directory.resolve("project.enclosurefx");
    var workspace = Workspace.create("Original");
    serializer.write(destination, workspace);
    var expected = FileVersion.capture(destination);
    Files.writeString(destination, "external change");

    var failure = assertThrows(WorkspaceSerializationException.class,
        () -> serializer.writeIfUnchanged(destination, workspace.withName("Updated"), expected));
    assertInstanceOf(FileConflictException.class, failure.getCause());
    assertEquals("external change", Files.readString(destination));
    assertNoTemporaryFiles();
  }

  @Test
  void conditionalInitialSaveDoesNotOverwriteCompetingFile() throws Exception {
    var serializer = WorkspaceSerializerFactory.create();
    var destination = directory.resolve("project.enclosurefx");
    var expected = FileVersion.capture(destination);
    Files.writeString(destination, "other process");

    var failure = assertThrows(WorkspaceSerializationException.class,
        () -> serializer.writeIfUnchanged(destination, Workspace.create("Original"), expected));
    assertInstanceOf(FileConflictException.class, failure.getCause());
    assertEquals("other process", Files.readString(destination));
    assertNoTemporaryFiles();
  }

  private void assertNoTemporaryFiles() throws Exception {
    try (var files = Files.list(directory)) {
      assertFalse(files.anyMatch(path -> path.getFileName().toString().endsWith(".tmp")));
    }
  }
}
