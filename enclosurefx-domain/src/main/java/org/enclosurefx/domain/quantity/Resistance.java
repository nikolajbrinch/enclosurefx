package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Resistance(Value ohms) {

  public Resistance {
    Objects.requireNonNull(ohms);
  }

  public static Resistance ohms(String value) {
    return ohms(Values.decimal(value));
  }

  public static Resistance ohms(Value value) {
    return new Resistance(value);
  }
}
