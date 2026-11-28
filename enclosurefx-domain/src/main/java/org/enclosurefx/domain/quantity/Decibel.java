package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Decibel(Value decibels) {

  public Decibel {
    Objects.requireNonNull(decibels);
  }

  public static Decibel decibels(String value) {
    return decibels(Values.decimal(value));
  }

  public static Decibel decibels(Value value) {
    return new Decibel(value);
  }

}
