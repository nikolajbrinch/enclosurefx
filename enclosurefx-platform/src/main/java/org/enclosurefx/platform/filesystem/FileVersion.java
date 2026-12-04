package org.enclosurefx.platform.filesystem;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

/**
 * Snapshot of a destination at the time saving is authorized.
 * Captures file identity, metadata and content to detect modifications.
 * A snapshot/check alone is not an atomic compare-and-swap operation.
 */
public record FileVersion(boolean exists, Path realPath, Object entryKey, Object targetKey,
                          long size, long modifiedMillis, String sha256) {
  public FileVersion {
    if (exists) {
      Objects.requireNonNull(realPath);
      Objects.requireNonNull(sha256);
    }
  }

  public static FileVersion capture(Path destination) throws IOException {
    var absolute = Objects.requireNonNull(destination).toAbsolutePath().normalize();
    if (!Files.exists(absolute, LinkOption.NOFOLLOW_LINKS)) {
      return new FileVersion(false, null, null, null, 0, 0, null);
    }

    var entry = Files.readAttributes(absolute, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
    var realPath = absolute.toRealPath();
    var before = Files.readAttributes(realPath, BasicFileAttributes.class);
    if (!before.isRegularFile()) {
      throw new IOException("Destination is not a regular file: " + absolute);
    }

    final String hash;
    try {
      var digest = MessageDigest.getInstance("SHA-256");
      try (InputStream input = Files.newInputStream(realPath)) {
        var buffer = new byte[8192];
        int count;
        while ((count = input.read(buffer)) != -1) {
          digest.update(buffer, 0, count);
        }
      }
      hash = HexFormat.of().formatHex(digest.digest());
    } catch (NoSuchAlgorithmException impossible) {
      throw new IllegalStateException("JDK does not provide SHA-256", impossible);
    }

    var after = Files.readAttributes(realPath, BasicFileAttributes.class);
    if (!Objects.equals(before.fileKey(), after.fileKey())
        || before.size() != after.size()
        || !before.lastModifiedTime().equals(after.lastModifiedTime())) {
      throw new FileConflictException(absolute, "The destination changed while being inspected");
    }

    return new FileVersion(true, realPath, entry.fileKey(), before.fileKey(),
        before.size(), before.lastModifiedTime().toMillis(), hash);
  }

  public void verifyUnchanged(Path destination) throws IOException {
    FileVersion current;
    try {
      current = capture(destination);
    } catch (java.nio.file.NoSuchFileException missing) {
      throw new FileConflictException(destination, "The destination disappeared or its link changed", missing);
    }
    if (!this.equals(current)) {
      throw new FileConflictException(destination, "The destination has been created, removed, or modified");
    }
  }
}
