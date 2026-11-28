package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Voltage(Value volts) {

  public Voltage {
    Objects.requireNonNull(volts);
  }

  public static Voltage volts(String value) {
    return volts(Values.decimal(value));
  }

  public static Voltage volts(Value value) {
    return new Voltage(value);
  }

}
