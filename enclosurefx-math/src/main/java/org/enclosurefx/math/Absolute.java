package org.enclosurefx.math;

import java.util.Objects;

public record Absolute(Value argument) implements Value {

  public Absolute {
    Objects.requireNonNull(argument);
  }
}
