package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record NominalImpedance(Value ohms) {

  public NominalImpedance {
    Objects.requireNonNull(ohms);
  }

  public static NominalImpedance ohms(String value) {
    return ohms(Values.decimal(value));
  }

  public static NominalImpedance ohms(Value value) {
    return new NominalImpedance(value);
  }
}
