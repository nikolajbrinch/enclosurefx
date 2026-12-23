package org.enclosurefx.ui.workspace;

import org.enclosurefx.platform.Exceptions;
import org.enclosurefx.platform.filesystem.FileConflictException;

/** Locate a save conflict anywhere in an exception's causal chain. */
final class SaveConflictCause {
  private SaveConflictCause() {}

  static boolean containsConflict(Throwable failure) {
    return Exceptions.containsCause(failure, FileConflictException.class);
  }
}
