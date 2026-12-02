package org.enclosurefx.platform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class FileSystemCapabilitiesTest {

  @TempDir
  Path directory;

  @Test
  void detectsCapabilitiesForExistingFile() throws Exception {
    var file = Files.writeString(directory.resolve("existing.txt"), "test");

    var capabilities = FileSystemCapabilities.detect(file);
    var store = Files.getFileStore(file);

    assertEquals(store.type(), capabilities.type());
    assertEquals(store.supportsFileAttributeView("posix"), capabilities.posix());
    assertEquals(store.supportsFileAttributeView("acl"), capabilities.acl());
    assertEquals(store.supportsFileAttributeView("dos"), capabilities.dos());
    assertEquals(store.supportsFileAttributeView("user"), capabilities.user());
  }

  @Test
  void detectsCapabilitiesForNewFileUsingParentDirectory() throws Exception {
    var file = directory.resolve("new.txt");

    var capabilities = FileSystemCapabilities.detect(file);

    assertFalse(Files.exists(file));
    assertEquals(Files.getFileStore(directory).type(), capabilities.type());
  }
}
