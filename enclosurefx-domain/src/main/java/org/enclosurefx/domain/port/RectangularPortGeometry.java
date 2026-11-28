package org.enclosurefx.domain.port;

import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Length;

public record RectangularPortGeometry(ParameterValue<Length> width, ParameterValue<Length> height) implements PortGeometry {

  public RectangularPortGeometry withWidth(ParameterValue<Length> width) {
    return new RectangularPortGeometry(width, height);
  }

  public RectangularPortGeometry withHeight(ParameterValue<Length> height) {
    return new RectangularPortGeometry(width, height);
  }
}
