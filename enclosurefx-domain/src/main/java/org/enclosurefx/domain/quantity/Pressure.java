package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Pressure(Value pascals) {

  public Pressure {
    Objects.requireNonNull(pascals);
  }

  public static Pressure pascals(String value) {
    return pascals(Values.decimal(value));
  }

  public static Pressure pascals(Value value) {
    return new Pressure(value);
  }

}
