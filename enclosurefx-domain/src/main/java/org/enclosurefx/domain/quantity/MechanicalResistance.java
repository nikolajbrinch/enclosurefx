package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record MechanicalResistance(Value newtonSecondsPerMetre) {

  public MechanicalResistance {
    Objects.requireNonNull(newtonSecondsPerMetre);
  }

  public static MechanicalResistance newtonSecondsPerMetre(String value) {
    return newtonSecondsPerMetre(Values.decimal(value));
  }

  public static MechanicalResistance newtonSecondsPerMetre(Value value) {
    return new MechanicalResistance(value);
  }
}
