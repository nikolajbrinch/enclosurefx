package org.enclosurefx.serialization.v1.serialization;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.DosFileAttributeView;
import java.nio.file.attribute.PosixFileAttributeView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.enclosurefx.platform.FileSystemCapabilities;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

/**
 * Writes a complete temporary file in the destination directory before
 * atomically replacing the destination. Never falls back to a non-atomic move.
 *
 * <p>Attribute preservation is best effort; a metadata failure does not prevent
 * an otherwise valid save. Atomic replacement does not promise fsync durability.
 */
final class AtomicFileWriter {

  private static final Logger LOG = LogManager.getLogger(AtomicFileWriter.class);

  @FunctionalInterface
  interface ContentWriter {
    void write(Path temporaryFile) throws IOException;
  }

  @FunctionalInterface
  interface MoveOperation {
    void move(Path source, Path target) throws IOException;
  }

  @FunctionalInterface
  interface MetadataOperation {
    void copy(Path source, Path temporary) throws IOException;
  }

  @FunctionalInterface
  private interface AttributeCopy {
    void run() throws IOException;
  }

  private AtomicFileWriter() {
  }

  static void write(Path destination, ContentWriter writer) throws IOException {
    write(destination, writer,
        (source, target) -> Files.move(source, target, ATOMIC_MOVE, REPLACE_EXISTING));
  }

  /** Package-private seam for deterministic failed-replacement tests. */
  static void write(Path destination, ContentWriter writer, MoveOperation move) throws IOException {
    write(destination, writer, move, AtomicFileWriter::preserveMetadata);
  }

  /** Package-private seam for deterministic failed-metadata tests. */
  static void write(Path destination, ContentWriter writer, MoveOperation move,
      MetadataOperation metadata) throws IOException {
    var absolute = destination.toAbsolutePath().normalize();
    // Resolve existing links before replacing a file, keeping the link itself intact.
    // Dangling links must not be overwritten as if they were new files.
    var target = Files.exists(absolute) || Files.isSymbolicLink(absolute)
        ? absolute.toRealPath()
        : absolute;
    rejectDosReadOnly(target);
    var temporary = Files.createTempFile(
        target.getParent(), "." + target.getFileName() + "-", ".tmp");
    Throwable failure = null;
    try {
      writer.write(temporary);
      if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
        try {
          metadata.copy(target, temporary);
        } catch (IOException | UnsupportedOperationException | SecurityException e) {
          LOG.warn("Could not preserve file metadata for {}: {}", target, e.toString(), e);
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

  private static void rejectDosReadOnly(Path target) throws IOException {
    if (!Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
      return;
    }
    var view = Files.getFileAttributeView(target, DosFileAttributeView.class);
    if (view != null && view.readAttributes().isReadOnly()) {
      throw new AccessDeniedException(target.toString(), null,
          "The existing file is marked read-only");
    }
  }

  private static void preserveMetadata(Path target, Path temporary) throws IOException {
    FileSystemCapabilities capabilities;
    try {
      capabilities = FileSystemCapabilities.detect(target);
    } catch (IOException | UnsupportedOperationException | SecurityException e) {
      LOG.warn("Could not detect file-system capabilities for {}: {}", target, e.toString(), e);
      return;
    }

    LOG.debug("File store for {}: type={}, posix={}, acl={}, dos={}, user={}",
        target, capabilities.type(), capabilities.posix(), capabilities.acl(),
        capabilities.dos(), capabilities.user());

    if (capabilities.posix()) {
      copyBestEffort("POSIX permissions", target, capabilities.type(), () -> {
        var original = Files.getFileAttributeView(target, PosixFileAttributeView.class);
        var replacement = Files.getFileAttributeView(temporary, PosixFileAttributeView.class);
        if (original != null && replacement != null) {
          replacement.setPermissions(original.readAttributes().permissions());
        }
      });
    }
    if (capabilities.acl()) {
      copyBestEffort("ACL", target, capabilities.type(), () -> {
        var original = Files.getFileAttributeView(target, AclFileAttributeView.class);
        var replacement = Files.getFileAttributeView(temporary, AclFileAttributeView.class);
        if (original != null && replacement != null) {
          replacement.setAcl(original.getAcl());
        }
      });
    }
  }

  private static void copyBestEffort(String name, Path target, String fileStore,
      AttributeCopy copy) {
    try {
      copy.run();
      LOG.debug("Preserved {} for {} (file store {})", name, target, fileStore);
    } catch (IOException | UnsupportedOperationException | SecurityException e) {
      LOG.warn("Could not preserve {} for {} (file store {}): {}",
          name, target, fileStore, e.toString(), e);
    }
  }
}
