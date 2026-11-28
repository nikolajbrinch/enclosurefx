package org.enclosurefx.physics;

import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.domain.quantity.Frequency;

public record FrequencyResponsePoint(
    Frequency frequency,
    Decibel magnitude
) implements ResponsePoint<Decibel> {

  @Override
  public Decibel value() {
    return magnitude;
  }
}
