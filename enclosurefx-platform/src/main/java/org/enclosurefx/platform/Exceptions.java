package org.enclosurefx.platform;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Objects;

public final class Exceptions {
  private Exceptions() {
  }

  public static Throwable rootCause(Throwable throwable) {
    var current = Objects.requireNonNull(throwable);
    var seen = Collections.newSetFromMap(new IdentityHashMap<Throwable, Boolean>());
    seen.add(current);

    while (current.getCause() != null && seen.add(current.getCause())) {
      current = current.getCause();
    }

    return current;
  }

  /**
   * Returns whether the causal chain contains an exception of the specified type.
   * Cyclic chains terminate after the first repeated instance.
   */
  public static boolean containsCause(Throwable throwable, Class<? extends Throwable> type) {
    Objects.requireNonNull(type);
    var seen = Collections.newSetFromMap(new IdentityHashMap<Throwable, Boolean>());
    for (var current = throwable;
        current != null && seen.add(current);
        current = current.getCause()) {
      if (type.isInstance(current)) {
        return true;
      }
    }
    return false;
  }

  public static String reason(Throwable throwable) {
    var cause = rootCause(throwable);
    var message = cause.getMessage();
    return message == null || message.isBlank()
        ? cause.getClass().getSimpleName()
        : message;
  }
}
