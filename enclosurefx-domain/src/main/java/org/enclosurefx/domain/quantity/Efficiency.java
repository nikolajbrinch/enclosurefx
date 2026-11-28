package org.enclosurefx.domain.quantity;

import java.util.Objects;

import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Efficiency(Value ratio) {

  public Efficiency {
    Objects.requireNonNull(ratio);
  }

  public static Efficiency ratio(String value) {
    return ratio(Values.decimal(value));
  }

  public static Efficiency ratio(Value value) {
    return new Efficiency(value);
  }

  public static Efficiency percent(String value) {
    return percent(Values.decimal(value));
  }

  public static Efficiency percent(Value value) {
    return new Efficiency(
        value.divide(Values.decimal("100"))
    );
  }
}
