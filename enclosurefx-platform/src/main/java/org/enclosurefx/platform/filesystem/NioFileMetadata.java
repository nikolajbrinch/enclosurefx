package org.enclosurefx.platform.filesystem;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.DosFileAttributeView;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Java NIO implementation selected from the actual destination file store. */
final class NioFileMetadata implements FileMetadata {
  private static final Logger LOG = LogManager.getLogger(NioFileMetadata.class);

  @FunctionalInterface
  private interface Copier {
    void copy(Path source, Path destination) throws IOException;
  }

  private record Strategy(String name, Copier copier) {}

  @Override
  public void verifyWritable(Path file) throws IOException {
    if (!Files.exists(file, LinkOption.NOFOLLOW_LINKS)) {
      return;
    }
    if (!Files.isWritable(file)) {
      throw new AccessDeniedException(file.toString(), null, "The existing file is not writable");
    }
    // A privileged process may pass isWritable even when the file has no write bits.
    var posix = Files.getFileAttributeView(file, PosixFileAttributeView.class);
    if (posix != null) {
      var permissions = posix.readAttributes().permissions();
      if (!permissions.contains(PosixFilePermission.OWNER_WRITE)
          && !permissions.contains(PosixFilePermission.GROUP_WRITE)
          && !permissions.contains(PosixFilePermission.OTHERS_WRITE)) {
        throw new AccessDeniedException(file.toString(), null, "The existing file is read-only");
      }
    }
    var dos = Files.getFileAttributeView(file, DosFileAttributeView.class);
    if (dos != null && dos.readAttributes().isReadOnly()) {
      throw new AccessDeniedException(file.toString(), null, "The existing file is read-only");
    }
  }

  @Override
  public void copy(Path original, Path replacement) {
    final String type;
    final List<Strategy> strategies = new ArrayList<>();
    try {
      var store = Files.getFileStore(original);
      type = store.type();
      if (store.supportsFileAttributeView(PosixFileAttributeView.class)) {
        strategies.add(new Strategy("POSIX", this::copyPosix));
      }
      if (store.supportsFileAttributeView(AclFileAttributeView.class)) {
        strategies.add(new Strategy("ACL", this::copyAcl));
      }
      LOG.debug("Metadata strategies for {} on {}: {}", original, type,
          strategies.stream().map(Strategy::name).toList());
    } catch (IOException | UnsupportedOperationException | SecurityException e) {
      LOG.warn("Cannot inspect metadata capabilities for {}: {}", original, e.toString());
      LOG.debug("Metadata capability inspection failure for {}", original, e);
      return;
    }

    for (var strategy : strategies) {
      try {
        strategy.copier().copy(original, replacement);
        LOG.debug("Copied {} metadata for {} on {}", strategy.name(), original, type);
      } catch (IOException | UnsupportedOperationException | SecurityException e) {
        LOG.warn("Could not copy {} metadata for {} on {}: {}",
            strategy.name(), original, type, e.toString());
        LOG.debug("Metadata copy failure for {} ({})", original, strategy.name(), e);
      }
    }
  }

  private void copyPosix(Path original, Path replacement) throws IOException {
    var from = Files.getFileAttributeView(original, PosixFileAttributeView.class);
    var to = Files.getFileAttributeView(replacement, PosixFileAttributeView.class);
    if (from != null && to != null) {
      var permissions = from.readAttributes().permissions();
      if (!permissions.equals(to.readAttributes().permissions())) {
        to.setPermissions(permissions);
      }
    }
  }

  private void copyAcl(Path original, Path replacement) throws IOException {
    var from = Files.getFileAttributeView(original, AclFileAttributeView.class);
    var to = Files.getFileAttributeView(replacement, AclFileAttributeView.class);
    if (from != null && to != null) {
      var originalAcl = from.getAcl();
      if (!originalAcl.equals(to.getAcl())) {
        to.setAcl(originalAcl);
      }
    }
  }
}
