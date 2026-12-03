package org.enclosurefx.platform.filesystem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.FileAlreadyExistsException;
import java.util.Objects;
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

  /**
   * Conditional workspace save. For a new file, a hard link to the fully written
   * temporary file provides an atomic create-if-absent without rename overwrite.
   * Unsupported hard-link providers fail closed. For existing files, the
   * snapshot is rechecked immediately before the atomic replacement; Java NIO
   * has no portable compare-and-swap rename, so a final race remains possible.
   */
  public static void writeIfUnchanged(Path destination, FileVersion expected,
      ContentWriter writer) throws IOException {
    Objects.requireNonNull(expected);
    writeConditional(destination, writer, expected, FileMetadata.system()::copy);
  }

  static void write(Path destination, ContentWriter writer, MoveOperation move) throws IOException {
    write(destination, writer, move, FileMetadata.system()::copy);
  }

  /**
   * Test seam for failed metadata transfers. In production the FileMetadata
   * implementation already logs and suppresses each individual copy failure.
   */
  private static void writeConditional(Path destination, ContentWriter writer,
      FileVersion expected, MetadataOperation metadata) throws IOException {
    var absolute = Objects.requireNonNull(destination).toAbsolutePath().normalize();
    expected.verifyUnchanged(absolute);
    var target = expected.exists() ? expected.realPath() : absolute;
    if (expected.exists()) {
      FileMetadata.system().verifyWritable(target);
    }

    var temporary = Files.createTempFile(
        target.getParent(), "." + target.getFileName() + "-", ".tmp");
    Throwable failure = null;
    try {
      writer.write(temporary);
      if (expected.exists()) {
        try {
          metadata.copy(target, temporary);
        } catch (IOException | UnsupportedOperationException | SecurityException e) {
          LOG.warn("Could not preserve file metadata for {}: {}", target, e.toString());
          LOG.debug("Metadata transfer failure for {}", target, e);
        }
        // This is an observation immediately before rename, not atomic CAS.
        expected.verifyUnchanged(absolute);
        Files.move(temporary, target, ATOMIC_MOVE, REPLACE_EXISTING);
      } else {
        // A hard link is installed only if the name is still absent. The
        // destination immediately refers to a fully serialized file; createLink
        // never replaces a competing file. Do not fall back to an unsafe move.
        expected.verifyUnchanged(absolute);
        try {
          Files.createLink(target, temporary);
        } catch (FileAlreadyExistsException conflict) {
          throw new FileConflictException(absolute,
              "Another process created the destination", conflict);
        } catch (UnsupportedOperationException unsupported) {
          throw new IOException("Atomic no-clobber creation is unsupported: " + absolute,
              unsupported);
        }
      }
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
          // A successfully linked destination is already complete and valid.
          throw cleanupFailure;
        }
      }
    }
  }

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
