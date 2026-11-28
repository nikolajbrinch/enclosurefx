package org.enclosurefx.domain.port;

public final class PortEndCorrections {

  private PortEndCorrections() {
  }

  public static EndCorrectionCoefficient forTermination(
      PortTermination termination
  ) {
    return termination.endCorrectionCoefficient();
  }

}
