package org.enclosurefx.physics;

import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;

public record ExcursionResponsePoint(Frequency frequency, Length excursion)
    implements ResponsePoint<Length> {

  @Override
  public Length value() {
    return excursion;
  }
}
