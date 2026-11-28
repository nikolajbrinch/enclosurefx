package org.enclosurefx.domain.port;

import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Length;

public record CircularPortGeometry(ParameterValue<Length> diameter) implements PortGeometry {

  public CircularPortGeometry withDiameter(ParameterValue<Length> parameter) {
    return new CircularPortGeometry(parameter);
  }
}
