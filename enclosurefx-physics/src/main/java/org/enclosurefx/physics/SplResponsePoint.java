package org.enclosurefx.physics;

import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.domain.quantity.Frequency;

public record SplResponsePoint(Frequency frequency, Decibel spl) implements ResponsePoint<Decibel> {

  @Override
  public Decibel value() {
    return spl;
  }
}
