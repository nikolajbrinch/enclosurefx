package org.enclosurefx.platform;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.DosFileAttributeView;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.UserDefinedFileAttributeView;

/**
 * Attribute views reported by the file store containing a path.
 * Availability is advisory: individual reads and writes can still fail.
 */
public record FileSystemCapabilities(
    String type, boolean posix, boolean acl, boolean dos, boolean user) {

  /**
   * For an existing file, inspect its store. For a new file, inspect its
   * existing parent directory instead.
   */
  public static FileSystemCapabilities detect(Path path) throws IOException {
    var absolute = path.toAbsolutePath().normalize();
    var location = Files.exists(absolute) ? absolute : absolute.getParent();
    var store = Files.getFileStore(location);
    return new FileSystemCapabilities(
        store.type(),
        store.supportsFileAttributeView(PosixFileAttributeView.class),
        store.supportsFileAttributeView(AclFileAttributeView.class),
        store.supportsFileAttributeView(DosFileAttributeView.class),
        store.supportsFileAttributeView(UserDefinedFileAttributeView.class));
  }
}
