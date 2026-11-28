package org.enclosurefx.math;

import java.math.BigDecimal;
import java.util.Objects;

public record DecimalLiteral(BigDecimal value) implements Value {

  public DecimalLiteral {
    Objects.requireNonNull(value);
  }

  public static DecimalLiteral of(BigDecimal value) {
    return new DecimalLiteral(value);
  }

  public static DecimalLiteral of(String value) {
    return of(new BigDecimal(value));
  }
}
