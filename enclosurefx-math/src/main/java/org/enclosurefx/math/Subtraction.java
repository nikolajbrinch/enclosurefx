package org.enclosurefx.math;

import java.util.Objects;

public record Subtraction(Value left, Value right) implements Value {

  public Subtraction {
    Objects.requireNonNull(left);
    Objects.requireNonNull(right);
  }
}
