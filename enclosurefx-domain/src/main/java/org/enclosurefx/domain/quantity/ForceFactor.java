package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record ForceFactor(Value teslaMetres) {

  public ForceFactor {
    Objects.requireNonNull(teslaMetres);
  }

  public static ForceFactor teslaMetres(String value) {
    return teslaMetres(Values.decimal(value));
  }

  public static ForceFactor teslaMetres(Value value) {
    return new ForceFactor(value);
  }
}
