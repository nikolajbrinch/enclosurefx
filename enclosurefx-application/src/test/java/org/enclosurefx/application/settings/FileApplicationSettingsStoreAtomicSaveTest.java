package org.enclosurefx.application.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class FileApplicationSettingsStoreAtomicSaveTest {

  @TempDir
  Path directory;

  @Test
  void savesAndReloadsSettingsWithoutLeavingTemporaryFiles() throws Exception {
    var file = directory.resolve("nested/settings.yaml");
    var store = new FileApplicationSettingsStore(file);
    store.save(ApplicationSettings.defaults());

    assertEquals(ApplicationSettings.defaults(), store.load());
    try (var files = Files.list(file.getParent())) {
      assertEquals(1, files.count(), "Temporary files must be removed after saving");
    }
  }

  @Test
  void refusesExistingReadOnlySettingsFileWithoutTruncatingIt() throws Exception {
    var file = directory.resolve("settings.yaml");
    var store = new FileApplicationSettingsStore(file);
    store.save(ApplicationSettings.defaults());
    Assumptions.assumeTrue(
        Files.getFileAttributeView(file, PosixFileAttributeView.class) != null,
        "POSIX file permissions unavailable");

    var originalContent = Files.readAllBytes(file);
    var originalPermissions = Files.getPosixFilePermissions(file);
    try {
      Files.setPosixFilePermissions(file, Set.of(PosixFilePermission.OWNER_READ));
      assertThrows(IllegalStateException.class, () -> store.save(ApplicationSettings.defaults()));
      org.junit.jupiter.api.Assertions.assertArrayEquals(originalContent, Files.readAllBytes(file));
      try (var files = Files.list(directory)) {
        assertEquals(1, files.count());
      }
    } finally {
      Files.setPosixFilePermissions(file, originalPermissions);
    }
  }
}
