package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Compliance(Value metresPerNewton) {

  public Compliance {
    Objects.requireNonNull(metresPerNewton);
  }

  public static Compliance metresPerNewton(String value) {
    return metresPerNewton(Values.decimal(value));
  }

  public static Compliance metresPerNewton(Value value) {
    return new Compliance(value);
  }
}
