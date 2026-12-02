package org.enclosurefx.serialization.v1.serialization;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class AtomicFileWriterTest {

  @TempDir
  Path directory;

  @Test
  void successfullyReplacesExistingFileAndRemovesTemporaryFile() throws Exception {
    var destination = directory.resolve("project.enclosurefx");
    Files.writeString(destination, "previous");

    AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "updated"));

    assertEquals("updated", Files.readString(destination));
    assertOnlyDestinationRemains(destination);
  }

  @Test
  void supportsInitialSaveWhenDestinationDoesNotExist() throws Exception {
    var destination = directory.resolve("new.enclosurefx");

    AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "created"));

    assertEquals("created", Files.readString(destination));
    assertOnlyDestinationRemains(destination);
  }

  @Test
  void failedSerializationPreservesOldFileAndRemovesTemporaryFile() throws Exception {
    var destination = directory.resolve("project.enclosurefx");
    Files.writeString(destination, "previous");
    var failure = new IOException("out of space");

    var thrown = assertThrows(IOException.class, () ->
        AtomicFileWriter.write(destination, temp -> {
          Files.writeString(temp, "incomplete");
          throw failure;
        }));

    assertEquals(failure, thrown);
    assertEquals("previous", Files.readString(destination));
    assertOnlyDestinationRemains(destination);
  }

  @Test
  void failedAtomicMovePreservesOldFileAndRemovesTemporaryFile() throws Exception {
    var destination = directory.resolve("project.enclosurefx");
    Files.writeString(destination, "previous");
    var failure = new IOException("move failed");

    var thrown = assertThrows(IOException.class, () ->
        AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "updated"),
            (source, target) -> { throw failure; }));

    assertEquals(failure, thrown);
    assertEquals("previous", Files.readString(destination));
    assertOnlyDestinationRemains(destination);
  }

  @Test
  void unsupportedAtomicMoveFailsWithoutUnsafeFallback() throws Exception {
    var destination = directory.resolve("project.enclosurefx");
    Files.writeString(destination, "previous");

    assertThrows(AtomicMoveNotSupportedException.class, () ->
        AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "updated"),
            (source, target) -> {
              throw new AtomicMoveNotSupportedException(source.toString(), target.toString(),
                  "unsupported filesystem");
            }));

    assertEquals("previous", Files.readString(destination));
    assertOnlyDestinationRemains(destination);
  }

  private void assertOnlyDestinationRemains(Path destination) throws IOException {
    assertTrue(Files.exists(destination));
    try (var files = Files.list(directory)) {
      assertEquals(1, files.count(), "Temporary file must not survive the save attempt");
    }
  }
}
