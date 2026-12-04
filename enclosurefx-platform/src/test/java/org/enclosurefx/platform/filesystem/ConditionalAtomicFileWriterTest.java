package org.enclosurefx.platform.filesystem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.FileSystemException;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class ConditionalAtomicFileWriterTest {
  @TempDir
  Path directory;

  @Test
  void createsNewFileWithoutClobberAndWithoutTemporaryFiles() throws Exception {
    var destination = directory.resolve("new.enclosurefx");
    var expected = FileVersion.capture(destination);

    AtomicFileWriter.writeIfUnchanged(destination, expected,
        temporary -> Files.writeString(temporary, "workspace"));

    assertEquals("workspace", Files.readString(destination));
    assertOnlyFiles("new.enclosurefx");
  }

  @Test
  void competingCreationDuringSerializationIsPreserved() throws Exception {
    var destination = directory.resolve("new.enclosurefx");
    var expected = FileVersion.capture(destination);

    assertThrows(FileConflictException.class,
        () -> AtomicFileWriter.writeIfUnchanged(destination, expected, temporary -> {
          Files.writeString(temporary, "workspace");
          Files.writeString(destination, "other process");
        }));

    assertEquals("other process", Files.readString(destination));
    assertOnlyFiles("new.enclosurefx");
  }

  @Test
  void otherProcessModifyingExistingFileBeforeSaveIsDetected() throws Exception {
    var destination = directory.resolve("existing.enclosurefx");
    Files.writeString(destination, "original");
    var expected = FileVersion.capture(destination);
    Files.writeString(destination, "external change");

    assertThrows(FileConflictException.class,
        () -> AtomicFileWriter.writeIfUnchanged(destination, expected,
            temporary -> Files.writeString(temporary, "workspace")));
    assertEquals("external change", Files.readString(destination));
    assertOnlyFiles("existing.enclosurefx");
  }

  @Test
  void changeDuringSerializationPreventsReplacement() throws Exception {
    var destination = directory.resolve("existing.enclosurefx");
    Files.writeString(destination, "original");
    var expected = FileVersion.capture(destination);

    assertThrows(FileConflictException.class,
        () -> AtomicFileWriter.writeIfUnchanged(destination, expected, temporary -> {
          Files.writeString(temporary, "workspace");
          Files.writeString(destination, "other process");
        }));

    assertEquals("other process", Files.readString(destination));
    assertOnlyFiles("existing.enclosurefx");
  }

  @Test
  void unchangedExistingDestinationCanBeReplaced() throws Exception {
    var destination = directory.resolve("existing.enclosurefx");
    Files.writeString(destination, "original");
    var expected = FileVersion.capture(destination);

    AtomicFileWriter.writeIfUnchanged(destination, expected,
        temporary -> Files.writeString(temporary, "workspace"));

    assertEquals("workspace", Files.readString(destination));
    assertOnlyFiles("existing.enclosurefx");
  }

  @Test
  void replacementWithSameSizeAndTimestampIsStillDetectedByHash() throws Exception {
    var destination = directory.resolve("existing.enclosurefx");
    Files.writeString(destination, "before");
    var expected = FileVersion.capture(destination);
    var modified = Files.getLastModifiedTime(destination);
    Files.writeString(destination, "change");
    Files.setLastModifiedTime(destination, modified);

    assertThrows(FileConflictException.class,
        () -> AtomicFileWriter.writeIfUnchanged(destination, expected,
            temporary -> Files.writeString(temporary, "workspace")));
    assertEquals("change", Files.readString(destination));
  }

  @Test
  void deletedExpectedFileIsNotSilentlyRecreated() throws Exception {
    var destination = directory.resolve("existing.enclosurefx");
    Files.writeString(destination, "original");
    var expected = FileVersion.capture(destination);
    Files.delete(destination);

    assertThrows(FileConflictException.class,
        () -> AtomicFileWriter.writeIfUnchanged(destination, expected,
            temporary -> Files.writeString(temporary, "workspace")));
    assertFalse(Files.exists(destination));
  }

  @Test
  void symlinkRetainsIdentityAndChecksUnderlyingContents() throws Exception {
    var actual = directory.resolve("actual.enclosurefx");
    var link = directory.resolve("alias.enclosurefx");
    Files.writeString(actual, "original");
    try {
      Files.createSymbolicLink(link, actual.getFileName());
    } catch (UnsupportedOperationException | java.nio.file.FileSystemException exception) {
      org.junit.jupiter.api.Assumptions.abort("Symlinks not supported: " + exception);
    }
    var expected = FileVersion.capture(link);

    AtomicFileWriter.writeIfUnchanged(link, expected,
        temporary -> Files.writeString(temporary, "workspace"));
    assertTrue(Files.isSymbolicLink(link));
    assertEquals("workspace", Files.readString(actual));
    assertOnlyFiles("actual.enclosurefx", "alias.enclosurefx");
  }

  @Test
  void fallsBackToAtomicReservationWhenProviderRejectsHardlinks() throws Exception {
    var destination = directory.resolve("usb.enclosurefx");
    var expected = FileVersion.capture(destination);

    AtomicFileWriter.writeConditional(destination,
        temporary -> Files.writeString(temporary, "complete workspace"), expected,
        (source, temporary) -> {},
        (link, source) -> {
          throw new FileSystemException(link.toString(), source.toString(), "Operation not permitted");
        });

    assertEquals("complete workspace", Files.readString(destination));
    assertOnlyFiles("usb.enclosurefx");
  }

  @Test
  void reservationFallbackPreservesCompetingFile() throws Exception {
    var destination = directory.resolve("usb.enclosurefx");
    var expected = FileVersion.capture(destination);

    assertThrows(FileConflictException.class, () ->
        AtomicFileWriter.writeConditional(destination,
            temporary -> {
              Files.writeString(temporary, "our data");
              Files.writeString(destination, "external data");
            }, expected, (source, temporary) -> {},
            (link, source) -> {
              throw new FileSystemException(link.toString(), source.toString(), "Operation not permitted");
            }));

    assertEquals("external data", Files.readString(destination));
    assertOnlyFiles("usb.enclosurefx");
  }

  @Test
  void rejectedDefaultPermissionsDoNotPreventNewFileSave() throws Exception {
    var destination = directory.resolve("permissions-rejected.enclosurefx");
    var expected = FileVersion.capture(destination);

    AtomicFileWriter.writeConditional(destination,
        temporary -> Files.writeString(temporary, "complete workspace"), expected,
        (source, temporary) -> {},
        Files::createLink,
        temporary -> { throw new java.nio.file.AccessDeniedException(temporary.toString()); });

    assertEquals("complete workspace", Files.readString(destination));
    assertOnlyFiles("permissions-rejected.enclosurefx");
  }

  @Test
  void unsupportedDefaultPermissionsDoNotPreventHardlinkFallback() throws Exception {
    var destination = directory.resolve("usb-permissions.enclosurefx");
    var expected = FileVersion.capture(destination);

    AtomicFileWriter.writeConditional(destination,
        temporary -> Files.writeString(temporary, "complete workspace"), expected,
        (source, temporary) -> {},
        (link, source) -> {
          throw new FileSystemException(link.toString(), source.toString(), "Operation not permitted");
        },
        temporary -> { throw new UnsupportedOperationException("POSIX attributes unavailable"); });

    assertEquals("complete workspace", Files.readString(destination));
    assertOnlyFiles("usb-permissions.enclosurefx");
  }

  @Test
  void newFilesUseNormalPosixPermissionsWhenSupported() throws Exception {
    var destination = directory.resolve("permissions.enclosurefx");
    var expected = FileVersion.capture(destination);
    var probe = directory.resolve("normal-file");
    Files.createFile(probe);
    try {
      org.junit.jupiter.api.Assumptions.assumeTrue(
          Files.getFileAttributeView(probe, PosixFileAttributeView.class) != null);
      var defaultPermissions = Files.getPosixFilePermissions(probe);
      AtomicFileWriter.writeIfUnchanged(destination, expected,
          temporary -> Files.writeString(temporary, "workspace"));
      assertEquals(defaultPermissions, Files.getPosixFilePermissions(destination));
    } finally {
      Files.deleteIfExists(probe);
    }
    assertOnlyFiles("permissions.enclosurefx");
  }

  private void assertOnlyFiles(String... names) throws Exception {
    try (var files = Files.list(directory)) {
      assertEquals(java.util.Set.of(names),
          files.map(path -> path.getFileName().toString()).collect(java.util.stream.Collectors.toSet()));
    }
  }
}
