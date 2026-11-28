package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Time(Value seconds) {

  public Time {
    Objects.requireNonNull(seconds);
  }

  public static Time seconds(String value) {
    return seconds(Values.decimal(value));
  }

  public static Time seconds(Value value) {
    return new Time(value);
  }

  public static Time milliseconds(String value) {
    return new Time(
        Values.decimal(value)
            .divide(1_000)
    );
  }

  public Value milliseconds() {
    return seconds.multiply(1_000);
  }
}
