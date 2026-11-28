package org.enclosurefx.math;

import java.util.Objects;

public record SquareRoot(
    Value argument
) implements Value {

  public SquareRoot {
    Objects.requireNonNull(argument);
  }
}
