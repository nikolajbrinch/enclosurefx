package org.enclosurefx.physics;

import org.enclosurefx.domain.quantity.Current;
import org.enclosurefx.domain.quantity.Frequency;

public record CurrentResponsePoint(
    Frequency frequency,
    Current current
) implements ResponsePoint<Current> {

  @Override
  public Current value() {
    return current;
  }
}
