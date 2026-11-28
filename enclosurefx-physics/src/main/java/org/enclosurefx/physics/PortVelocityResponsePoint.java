package org.enclosurefx.physics;

import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Velocity;

public record PortVelocityResponsePoint(
    Frequency frequency,
    Velocity velocity
) implements ResponsePoint<Velocity> {

  @Override
  public Velocity value() {
    return velocity;
  }
}
