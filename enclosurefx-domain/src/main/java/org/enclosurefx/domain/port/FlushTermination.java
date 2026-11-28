package org.enclosurefx.domain.port;

public record FlushTermination()
    implements PortInletTermination, PortOutletTermination {

  @Override
  public EndCorrectionCoefficient endCorrectionCoefficient() {
    return EndCorrectionCoefficients.FLUSH;
  }
}
