package org.enclosurefx.physics;

import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Time;

public record GroupDelayResponsePoint(
    Frequency frequency,
    Time seconds) implements ResponsePoint<Time> {

  @Override
  public Time value() {
    return seconds;
  }
}
