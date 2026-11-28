package org.enclosurefx.math;

import java.util.Objects;

public record Power(
    Value base,
    Value exponent
) implements Value {

  public Power {
    Objects.requireNonNull(base);
    Objects.requireNonNull(exponent);
  }
}
