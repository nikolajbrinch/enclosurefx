package org.enclosurefx.domain.port;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record EndCorrectionCoefficient(Value value) {

  public EndCorrectionCoefficient {
    Objects.requireNonNull(value);
  }

  public static EndCorrectionCoefficient of(String value) {
    return of(Values.decimal(value));
  }

  public static EndCorrectionCoefficient of(Value value) {
    return new EndCorrectionCoefficient(value);
  }
}
