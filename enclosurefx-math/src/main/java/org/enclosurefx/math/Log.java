package org.enclosurefx.math;

import java.util.Objects;

public record Log(
    Value argument,
    Value base
) implements Value {

  public Log {
    Objects.requireNonNull(argument);
    Objects.requireNonNull(base);
  }
}
