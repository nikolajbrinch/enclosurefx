package org.enclosurefx.physics;

import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Power;

public record PowerResponsePoint(
    Frequency frequency,
    Power power
) implements ResponsePoint<Power> {

  @Override
  public Power value() {
    return power;
  }
}
