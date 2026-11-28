package org.enclosurefx.domain.port;

import static org.enclosurefx.domain.parameter.Parameters.missing;

import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Length;

public record Port(
    PortGeometry geometry,
    ParameterValue<Length> length,
    PortInletTermination inlet,
    PortOutletTermination outlet
) {

  public static Port emptyRectangular() {
    return new Port(
        new RectangularPortGeometry(
            missing(),
            missing()
        ),
        missing(),
        new FlushTermination(),
        new FreeTermination()
    );
  }

  public static Port emptyCircular() {
    return new Port(
        new CircularPortGeometry(missing()),
        missing(),
        new FlushTermination(),
        new FreeTermination()
    );
  }

  public Port withLength(ParameterValue<Length> parameter) {
    return new Port(
        geometry,
        parameter,
        inlet,
        outlet
    );
  }

  public Port withGeometry(PortGeometry geometry) {
    return new Port(
        geometry,
        length,
        inlet,
        outlet
    );
  }

  public Port withInletTermination(PortInletTermination inlet) {
    return new Port(
        geometry,
        length,
        inlet,
        outlet
    );
  }

  public Port withOutletTermination(PortOutletTermination outlet) {
    return new Port(
        geometry,
        length,
        inlet,
        outlet
    );
  }
}
