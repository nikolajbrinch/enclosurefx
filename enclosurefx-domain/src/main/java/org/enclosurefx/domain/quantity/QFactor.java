package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record QFactor(Value value) {

  public QFactor {
    Objects.requireNonNull(value);
  }

  public static QFactor of(String value) {
    return of(Values.decimal(value));
  }

  public static QFactor of(Value value) {
    return new QFactor(value);
  }

}
