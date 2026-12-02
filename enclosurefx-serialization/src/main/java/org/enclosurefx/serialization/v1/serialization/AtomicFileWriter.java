package org.enclosurefx.serialization.v1.serialization;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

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
    var temporary = Files.createTempFile(
        absolute.getParent(), "." + absolute.getFileName() + "-", ".tmp");
    Throwable failure = null;
    try {
      writer.write(temporary);
      move.move(temporary, absolute);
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
}
