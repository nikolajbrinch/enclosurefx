package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Mass(Value kilograms) {

  public Mass {
    Objects.requireNonNull(kilograms);
  }

  public static Mass kilograms(String value) {
    return kilograms(Values.decimal(value));
  }

  public static Mass kilograms(Value value) {
    return new Mass(value);
  }

  public static Mass grams(String value) {
    return kilograms(Values.decimal(value).divide(1_000));
  }

}
