package org.enclosurefx.physics;

import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Resistance;

public record ImpedanceResponsePoint(
    Frequency frequency,
    Resistance impedance
) implements ResponsePoint<Resistance> {

  @Override
  public Resistance value() {
    return impedance;
  }
}
