package org.enclosurefx.platform.filesystem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFileAttributeView;
import java.util.Locale;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.DosFileAttributeView;
import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import java.util.Set;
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

  @Test
  void preservesPermissionsOfExistingFileOnPosixFileSystems() throws Exception {
    var destination = directory.resolve("project.enclosurefx");
    Files.writeString(destination, "previous");
    var posix = Files.getFileAttributeView(destination, PosixFileAttributeView.class);
    if (posix != null) {
      var originalPermissions = Set.of(
          PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE,
          PosixFilePermission.GROUP_READ, PosixFilePermission.OTHERS_READ);
      Files.setPosixFilePermissions(destination, originalPermissions);

      AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "updated"));

      assertEquals(originalPermissions, Files.getPosixFilePermissions(destination));
    } else {
      assertFalse(Files.getFileStore(destination)
          .supportsFileAttributeView(PosixFileAttributeView.class));
      AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "updated"));
    }
    assertEquals("updated", Files.readString(destination));
    assertOnlyDestinationRemains(destination);
  }

  @Test
  void savingThroughSymbolicLinkUpdatesTargetAndPreservesLink() throws Exception {
    var target = directory.resolve("actual.enclosurefx");
    var link = directory.resolve("alias.enclosurefx");
    Files.writeString(target, "previous");
    if (tryCreateSymbolicLink(link, target.getFileName())) {
      AtomicFileWriter.write(link, temp -> Files.writeString(temp, "updated"));

      assertTrue(Files.isSymbolicLink(link), "Saving must not replace the symbolic link");
      assertEquals("updated", Files.readString(target));
      assertEquals("updated", Files.readString(link));
      assertOnlyNamedFilesRemain("actual.enclosurefx", "alias.enclosurefx");
    } else {
      // Some Windows configurations forbid creating symbolic links. Confirm
      // the failed setup left no alias and normal atomic writing still works.
      assertFalse(Files.exists(link));
      AtomicFileWriter.write(target, temp -> Files.writeString(temp, "updated"));
      assertEquals("updated", Files.readString(target));
      assertOnlyDestinationRemains(target);
    }
  }

  @Test
  void danglingSymbolicLinkFailsWithoutReplacingTheLink() throws Exception {
    var link = directory.resolve("broken.enclosurefx");
    if (tryCreateSymbolicLink(link, Path.of("missing.enclosurefx"))) {
      assertThrows(IOException.class, () ->
          AtomicFileWriter.write(link, temp -> Files.writeString(temp, "unexpected")));

      assertTrue(Files.isSymbolicLink(link));
      assertFalse(Files.exists(directory.resolve("missing.enclosurefx")));
      assertOnlyNamedFilesRemain("broken.enclosurefx");
    } else {
      assertFalse(Files.exists(link));
      assertFalse(Files.exists(directory.resolve("missing.enclosurefx")));
      // The unsupported symlink configuration is valid; creation of a new,
      // ordinary workspace must still succeed.
      var destination = directory.resolve("regular.enclosurefx");
      AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "created"));
      assertEquals("created", Files.readString(destination));
      assertOnlyDestinationRemains(destination);
    }
  }

  private boolean tryCreateSymbolicLink(Path link, Path target) throws IOException {
    try {
      Files.createSymbolicLink(link, target);
      return true;
    } catch (UnsupportedOperationException | java.nio.file.FileSystemException e) {
      // Permission restrictions and unsupported symlinks are environmental
      // capabilities, not assertion failures. Other I/O failures still fail.
      return false;
    }
  }

  @Test
  void metadataFailureDoesNotPreventAtomicReplacement() throws Exception {
    var destination = directory.resolve("project.enclosurefx");
    Files.writeString(destination, "previous");

    AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "updated"),
        (source, target) -> Files.move(source, target, ATOMIC_MOVE, REPLACE_EXISTING),
        (source, temp) -> { throw new IOException("permissions rejected by share"); });

    assertEquals("updated", Files.readString(destination));
    assertOnlyDestinationRemains(destination);
  }

  @Test
  void preservesExistingAclWhenSupported() throws Exception {
    var destination = directory.resolve("acl.enclosurefx");
    Files.writeString(destination, "previous");
    var view = Files.getFileAttributeView(destination, AclFileAttributeView.class);
    assertRequiredWindowsView(destination, AclFileAttributeView.class, view != null);
    if (view != null) {
      var acl = view.getAcl();

      AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "updated"));

      var replacementView = Files.getFileAttributeView(destination, AclFileAttributeView.class);
      assertTrue(replacementView != null, "ACL support disappeared after replacement");
      assertEquals(acl, replacementView.getAcl());
    } else {
      assertFalse(Files.getFileStore(destination)
          .supportsFileAttributeView(AclFileAttributeView.class));
      AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "updated"));
    }
    assertEquals("updated", Files.readString(destination));
    assertOnlyDestinationRemains(destination);
  }

  @Test
  void refusesExistingDosReadOnlyFile() throws Exception {
    var destination = directory.resolve("readonly.enclosurefx");
    Files.writeString(destination, "previous");
    var view = Files.getFileAttributeView(destination, DosFileAttributeView.class);
    assertRequiredWindowsView(destination, DosFileAttributeView.class, view != null);
    if (view != null) {
      view.setReadOnly(true);
      try {
        assertThrows(java.nio.file.AccessDeniedException.class, () ->
            AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "updated")));
        assertEquals("previous", Files.readString(destination));
        assertOnlyDestinationRemains(destination);
      } finally {
        view.setReadOnly(false);
      }
    } else {
      assertFalse(Files.getFileStore(destination)
          .supportsFileAttributeView(DosFileAttributeView.class));
      AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "updated"));
      assertEquals("updated", Files.readString(destination));
      assertOnlyDestinationRemains(destination);
    }
  }

  @Test
  void refusesExistingPosixReadOnlyFile() throws Exception {
    var destination = directory.resolve("posix-readonly.enclosurefx");
    Files.writeString(destination, "previous");
    var posix = Files.getFileAttributeView(destination,
        java.nio.file.attribute.PosixFileAttributeView.class);
    if (posix != null) {
      var original = Files.getPosixFilePermissions(destination);
      try {
        Files.setPosixFilePermissions(destination, Set.of(
            PosixFilePermission.OWNER_READ, PosixFilePermission.GROUP_READ,
            PosixFilePermission.OTHERS_READ));
        assertThrows(java.nio.file.AccessDeniedException.class, () ->
            AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "updated")));
        assertEquals("previous", Files.readString(destination));
        assertOnlyDestinationRemains(destination);
      } finally {
        Files.setPosixFilePermissions(destination, original);
      }
    } else {
      assertFalse(Files.getFileStore(destination)
          .supportsFileAttributeView(PosixFileAttributeView.class));
      AtomicFileWriter.write(destination, temp -> Files.writeString(temp, "updated"));
      assertEquals("updated", Files.readString(destination));
      assertOnlyDestinationRemains(destination);
    }
  }

  /**
   * On a normal Windows NTFS CI workspace, ACL and DOS views are contractual.
   * For other stores (including network mounts), check actual file-store support.
   */
  private void assertRequiredWindowsView(Path file,
      Class<? extends java.nio.file.attribute.FileAttributeView> viewType,
      boolean supported) throws IOException {
    var store = Files.getFileStore(file);
    if (System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win")
        && "ntfs".equalsIgnoreCase(store.type())) {
      assertTrue(supported, () -> "Expected " + viewType.getSimpleName()
          + " on Windows NTFS; file store " + store.type());
    }
  }

  private void assertOnlyNamedFilesRemain(String... filenames) throws IOException {
    try (var files = Files.list(directory)) {
      assertEquals(Set.of(filenames),
          files.map(path -> path.getFileName().toString()).collect(java.util.stream.Collectors.toSet()));
    }
  }

  private void assertOnlyDestinationRemains(Path destination) throws IOException {
    assertTrue(Files.exists(destination));
    try (var files = Files.list(directory)) {
      assertEquals(1, files.count(), "Temporary file must not survive the save attempt");
    }
  }
}
