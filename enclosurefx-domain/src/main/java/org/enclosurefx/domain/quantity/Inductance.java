package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Inductance(Value henries) {

  public Inductance {
    Objects.requireNonNull(henries);
  }

  public static Inductance henries(String value) {
    return henries(Values.decimal(value));
  }

  public static Inductance henries(Value value) {
    return new Inductance(value);
  }

  public static Inductance millihenries(String value) {
    return henries(Values.decimal(value).divide(1_000));
  }

}
