package org.enclosurefx.domain.port;

import java.util.Objects;

public record UserDefinedTermination(EndCorrectionCoefficient endCorrectionCoefficient) implements PortInletTermination,
    PortOutletTermination {

  public UserDefinedTermination {
    Objects.requireNonNull(endCorrectionCoefficient, "endCorrectionCoefficient must not be null");
  }
}
