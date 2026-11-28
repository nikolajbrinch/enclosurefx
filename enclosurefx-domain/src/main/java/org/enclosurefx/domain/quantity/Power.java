package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Power(Value watts) {

  public Power {
    Objects.requireNonNull(watts);
  }

  public static Power watts(String value) {
    return watts(Values.decimal(value));
  }

  public static Power watts(Value value) {
    return new Power(value);
  }
}
