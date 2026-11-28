package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Frequency(Value hertz) {

  public Frequency {
    Objects.requireNonNull(hertz);
  }

  public static Frequency hertz(String value) {
    return hertz(Values.decimal(value));
  }

  public static Frequency hertz(Value value) {
    return new Frequency(value);
  }
}
