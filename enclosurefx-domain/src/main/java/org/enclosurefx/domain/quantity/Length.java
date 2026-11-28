package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Length(Value metres) {

  public Length {
    Objects.requireNonNull(metres);
  }

  public static Length metres(String value) {
    return metres(Values.decimal(value));
  }

  public static Length metres(Value value) {
    return new Length(value);
  }

  public static Length millimetres(String value) {
    return new Length(
        Values.decimal(value)
            .divide(1_000)
    );
  }

  public Value millimetres() {
    return metres.multiply(1_000);
  }
}
