package org.enclosurefx.math;

import java.util.Objects;

public record Addition(Value left, Value right) implements Value {

  public Addition {
    Objects.requireNonNull(left);
    Objects.requireNonNull(right);
  }
}
