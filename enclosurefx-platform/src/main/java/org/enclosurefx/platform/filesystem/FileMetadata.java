package org.enclosurefx.platform.filesystem;

import java.io.IOException;
import java.nio.file.Path;

/**
 * File metadata policy independent of the platform's underlying attribute views.
 * Access checks are strict; metadata preservation is best effort.
 */
public interface FileMetadata {

  /** Reject an existing file that the current process cannot write. */
  void verifyWritable(Path file) throws IOException;

  /** Attempt to preserve supported metadata without failing the save. */
  void copy(Path original, Path replacement);

  static FileMetadata system() {
    return new NioFileMetadata();
  }
}
