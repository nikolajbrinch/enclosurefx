package org.enclosurefx.platform.filesystem;

import java.io.IOException;
import java.nio.file.Path;

/** A selected save destination no longer matches what the user authorized. */
public final class FileConflictException extends IOException {
  public FileConflictException(Path destination, String reason) {
    super("Save conflict for " + destination + ": " + reason);
  }

  public FileConflictException(Path destination, String reason, Throwable cause) {
    super("Save conflict for " + destination + ": " + reason, cause);
  }
}
