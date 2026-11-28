package org.enclosurefx.domain.port;

public sealed interface PortTermination
    permits PortInletTermination, PortOutletTermination {

  EndCorrectionCoefficient endCorrectionCoefficient();
}
