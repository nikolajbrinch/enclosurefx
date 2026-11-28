package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Current(Value amperes) {

  public Current {
    Objects.requireNonNull(amperes);
  }

  public static Current amperes(String value) {
    return amperes(Values.decimal(value));
  }

  public static Current amperes(Value value) {
    return new Current(value);
  }

}
