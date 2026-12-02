package org.enclosurefx.serialization.v1.serialization;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.LinkOption;
import java.nio.file.attribute.PosixFileAttributeView;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

/**
 * Writes a complete temporary file in the destination directory before
 * atomically replacing the destination. Never falls back to a non-atomic move.
 *
 * <p>Atomic replacement protects against partial writes to an existing file;
 * it does not promise power-loss durability (fsync).
 */
final class AtomicFileWriter {

  @FunctionalInterface
  interface ContentWriter {
    void write(Path temporaryFile) throws IOException;
  }

  @FunctionalInterface
  interface MoveOperation {
    void move(Path source, Path target) throws IOException;
  }

  private AtomicFileWriter() {
  }

  static void write(Path destination, ContentWriter writer) throws IOException {
    write(destination, writer,
        (source, target) -> Files.move(source, target, ATOMIC_MOVE, REPLACE_EXISTING));
  }

  /** Package-private seam for deterministic failed-replacement tests. */
  static void write(Path destination, ContentWriter writer, MoveOperation move) throws IOException {
    var absolute = destination.toAbsolutePath().normalize();
    // Resolve existing links before replacing a file, keeping the link itself intact.
    // A dangling link is an error, not a new destination to overwrite.
    var target = Files.exists(absolute) || Files.isSymbolicLink(absolute)
        ? absolute.toRealPath()
        : absolute;
    var temporary = Files.createTempFile(
        target.getParent(), "." + target.getFileName() + "-", ".tmp");
    Throwable failure = null;
    try {
      writer.write(temporary);
      preservePosixPermissions(target, temporary);
      move.move(temporary, target);
    } catch (IOException | RuntimeException | Error e) {
      failure = e;
      throw e;
    } finally {
      try {
        Files.deleteIfExists(temporary);
      } catch (IOException cleanupFailure) {
        if (failure != null) {
          failure.addSuppressed(cleanupFailure);
        } else {
          throw cleanupFailure;
        }
      }
    }
  }

  private static void preservePosixPermissions(Path target, Path temporary) throws IOException {
    if (!Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
      return;
    }
    var originalView = Files.getFileAttributeView(target, PosixFileAttributeView.class);
    var temporaryView = Files.getFileAttributeView(temporary, PosixFileAttributeView.class);
    if (originalView != null && temporaryView != null) {
      temporaryView.setPermissions(originalView.readAttributes().permissions());
    }
  }
}
