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

  public static String reason(Throwable throwable) {
    var cause = rootCause(throwable);
    var message = cause.getMessage();
    return message == null || message.isBlank()
        ? cause.getClass().getSimpleName()
        : message;
  }
}
