package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Velocity(Value metresPerSecond) {

  public Velocity {
    Objects.requireNonNull(metresPerSecond);
  }

  public static Velocity metresPerSecond(String value) {
    return metresPerSecond(Values.decimal(value));
  }

  public static Velocity metresPerSecond(Value value) {
    return new Velocity(value);
  }

}
