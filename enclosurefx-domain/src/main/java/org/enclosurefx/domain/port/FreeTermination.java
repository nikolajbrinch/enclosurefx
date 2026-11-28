package org.enclosurefx.domain.port;

public record FreeTermination()
    implements PortInletTermination, PortOutletTermination {

  @Override
  public EndCorrectionCoefficient endCorrectionCoefficient() {
    return EndCorrectionCoefficients.FREE;
  }
}
