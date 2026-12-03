package org.enclosurefx.platform.filesystem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

/**
 * Writes into the destination directory and atomically replaces the target
 * only when a complete temporary file exists. No non-atomic fallback or
 * power-loss durability guarantee is provided.
 */
public final class AtomicFileWriter {
  private static final Logger LOG = LogManager.getLogger(AtomicFileWriter.class);

  @FunctionalInterface
  public interface ContentWriter {
    void write(Path temporary) throws IOException;
  }

  @FunctionalInterface
  interface MoveOperation {
    void move(Path temporary, Path destination) throws IOException;
  }

  @FunctionalInterface
  interface MetadataOperation {
    void copy(Path source, Path temporary) throws IOException;
  }

  private AtomicFileWriter() {
  }

  public static void write(Path destination, ContentWriter writer) throws IOException {
    write(destination, writer,
        (source, target) -> Files.move(source, target, ATOMIC_MOVE, REPLACE_EXISTING));
  }

  static void write(Path destination, ContentWriter writer, MoveOperation move) throws IOException {
    write(destination, writer, move, FileMetadata.system()::copy);
  }

  /**
   * Test seam for failed metadata transfers. In production the FileMetadata
   * implementation already logs and suppresses each individual copy failure.
   */
  static void write(Path destination, ContentWriter writer, MoveOperation move,
      MetadataOperation metadata) throws IOException {
    var absolute = destination.toAbsolutePath().normalize();
    // An existing symbolic link must keep pointing to its target.
    // Dangling symlinks are deliberately not treated as new files.
    var target = Files.exists(absolute) || Files.isSymbolicLink(absolute)
        ? absolute.toRealPath()
        : absolute;
    FileMetadata.system().verifyWritable(target);

    var temporary = Files.createTempFile(
        target.getParent(), "." + target.getFileName() + "-", ".tmp");
    Throwable failure = null;
    try {
      writer.write(temporary);
      if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
        try {
          metadata.copy(target, temporary);
        } catch (IOException | UnsupportedOperationException | SecurityException e) {
          LOG.warn("Could not preserve file metadata for {}: {}", target, e.toString());
          LOG.debug("Metadata transfer failure for {}", target, e);
        }
      }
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
}
