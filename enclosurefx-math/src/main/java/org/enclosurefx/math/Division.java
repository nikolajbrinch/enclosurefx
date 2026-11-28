package org.enclosurefx.math;

import java.util.Objects;

public record Division(
    Value left,
    Value right
) implements Value {

  public Division {
    Objects.requireNonNull(left);
    Objects.requireNonNull(right);
  }
}
