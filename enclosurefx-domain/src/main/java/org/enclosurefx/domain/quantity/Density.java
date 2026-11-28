package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Density(Value kilogramsPerCubicMetre) {

  public Density {
    Objects.requireNonNull(kilogramsPerCubicMetre);
  }

  public static Density kilogramsPerCubicMetre(String value) {
    return kilogramsPerCubicMetre(Values.decimal(value));
  }

  public static Density kilogramsPerCubicMetre(Value value) {
    return new Density(value);
  }

}
