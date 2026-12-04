package org.enclosurefx.platform.filesystem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileSystemException;
import java.util.UUID;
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
  interface LinkOperation {
    void create(Path link, Path existing) throws IOException;
  }

  @FunctionalInterface
  interface MetadataOperation {
    void copy(Path source, Path temporary) throws IOException;
  }

  @FunctionalInterface
  interface PermissionOperation {
    void apply(Path temporary) throws IOException;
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
   * When hard links are unavailable, a create-new reservation and atomic move
   * provide a best-effort fallback (not an atomic compare-and-swap).
   * For existing files, the
   * snapshot is rechecked immediately before the atomic replacement; Java NIO
   * has no portable compare-and-swap rename, so a final race remains possible.
   */
  public static void writeIfUnchanged(Path destination, FileVersion expected,
      ContentWriter writer) throws IOException {
    Objects.requireNonNull(expected);
    writeConditional(destination, writer, expected, FileMetadata.system()::copy,
        Files::createLink);
  }

  static void write(Path destination, ContentWriter writer, MoveOperation move) throws IOException {
    write(destination, writer, move, FileMetadata.system()::copy);
  }

  /**
   * Test seam for failed metadata transfers. In production the FileMetadata
   * implementation already logs and suppresses each individual copy failure.
   */
  static void writeConditional(Path destination, ContentWriter writer,
      FileVersion expected, MetadataOperation metadata, LinkOperation link) throws IOException {
    writeConditional(destination, writer, expected, metadata, link,
        AtomicFileWriter::copyDefaultPermissions);
  }

  /** Test seam for a provider that advertises POSIX permissions but rejects them. */
  static void writeConditional(Path destination, ContentWriter writer,
      FileVersion expected, MetadataOperation metadata, LinkOperation link,
      PermissionOperation permissions) throws IOException {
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
        // A newly created document should inherit standard file permissions,
        // not the restricted 0600 permissions of Files.createTempFile.
        try {
          permissions.apply(temporary);
        } catch (IOException | UnsupportedOperationException | SecurityException e) {
          LOG.warn("Could not apply default file permissions for {}: {}", target, e.toString());
          LOG.debug("Default file permissions failure for {}", target, e);
        }
        try {
          link.create(target, temporary);
        } catch (FileAlreadyExistsException conflict) {
          throw new FileConflictException(absolute,
              "Another process created the destination", conflict);
        } catch (UnsupportedOperationException | FileSystemException unsupported) {
          // A file already existing is a conflict, not a reason to fall back.
          if (unsupported instanceof FileAlreadyExistsException) {
            throw new FileConflictException(absolute,
                "Another process created the destination", unsupported);
          }
          reserveAndReplace(target, temporary, unsupported);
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

  /**
   * Match normal Files.createFile permissions without exposing the partially
   * written temporary document. The probe file is empty and removed before the
   * destination is installed. Other attribute views keep provider defaults.
   */
  private static void copyDefaultPermissions(Path temporary) throws IOException {
    if (Files.getFileAttributeView(temporary,
        java.nio.file.attribute.PosixFileAttributeView.class) == null) {
      return;
    }
    Path probe = createDefaultPermissionTemp(temporary);
    try {
      var permissions = Files.getPosixFilePermissions(probe);
      Files.setPosixFilePermissions(temporary, permissions);
    } finally {
      Files.deleteIfExists(probe);
    }
  }

  private static Path createDefaultPermissionTemp(Path destination) throws IOException {
    for (int attempt = 0; attempt < 20; attempt++) {
      var candidate = destination.resolveSibling(
          "." + destination.getFileName() + "-" + UUID.randomUUID() + ".tmp");
      try {
        return Files.createFile(candidate);
      } catch (FileAlreadyExistsException collision) {
        // Retry with a new random name; never truncate someone else's file.
      }
    }
    throw new IOException("Could not allocate a unique temporary file for " + destination);
  }

  /**
   * Best-effort fallback for providers without hardlinks: an atomic name
   * reservation followed by version verification and atomic replacement.
   * Neither the reservation check nor cleanup is an atomic compare-and-swap.
   */
  private static void reserveAndReplace(Path destination, Path temporary,
      Exception hardLinkFailure) throws IOException {
    try {
      Files.createFile(destination);
    } catch (FileAlreadyExistsException conflict) {
      throw new FileConflictException(destination,
          "Another process created the destination", conflict);
    } catch (IOException | UnsupportedOperationException failure) {
      failure.addSuppressed(hardLinkFailure);
      throw failure;
    }

    // The reserved file is intentionally left in place if any later step fails.
    // A check-then-delete cleanup cannot guarantee ownership: another process
    // could replace the reservation after our last check, and deleting it would
    // reintroduce the data-loss defect. Users can choose a different name.
    var reservation = FileVersion.capture(destination);
    if (!reservation.exists() || reservation.size() != 0) {
      throw new FileConflictException(destination, "The reservation was modified");
    }
    reservation.verifyUnchanged(destination);
    Files.move(temporary, destination, ATOMIC_MOVE, REPLACE_EXISTING);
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
