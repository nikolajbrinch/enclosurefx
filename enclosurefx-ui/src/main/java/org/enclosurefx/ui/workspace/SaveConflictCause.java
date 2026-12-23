package org.enclosurefx.ui.workspace;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import org.enclosurefx.platform.filesystem.FileConflictException;

/** Locate a save conflict anywhere in an exception's causal chain. */
final class SaveConflictCause {
  private SaveConflictCause() {}

  static boolean containsConflict(Throwable failure) {
    Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
    for (var cause = failure; cause != null && visited.add(cause); cause = cause.getCause()) {
      if (cause instanceof FileConflictException) {
        return true;
      }
    }
    return false;
  }
}
