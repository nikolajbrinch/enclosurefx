package org.enclosurefx.math;

import java.util.Objects;

public record Multiplication(
    Value left,
    Value right
) implements Value {

  public Multiplication {
    Objects.requireNonNull(left);
    Objects.requireNonNull(right);
  }
}
