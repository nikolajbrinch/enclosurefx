package org.enclosurefx.domain.port;

import java.util.Objects;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Length;

public record FlaredTermination(ParameterValue<Length> flareRadius,
                                EndCorrectionCoefficient endCorrectionCoefficient)
    implements PortInletTermination, PortOutletTermination {

  public FlaredTermination {
    Objects.requireNonNull(endCorrectionCoefficient, "endCorrectionCoefficient must not be null");
  }
}
