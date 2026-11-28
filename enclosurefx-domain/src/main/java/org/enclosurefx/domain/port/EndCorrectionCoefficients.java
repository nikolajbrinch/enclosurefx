package org.enclosurefx.domain.port;

public final class EndCorrectionCoefficients {


  public static final EndCorrectionCoefficient FREE =
      EndCorrectionCoefficient.of("0.30665");

  public static final EndCorrectionCoefficient FLUSH =
      EndCorrectionCoefficient.of("0.42441");

  public static final EndCorrectionCoefficient DEFAULT =
      new EndCorrectionCoefficient(FREE.value().add(FLUSH.value()));

  private EndCorrectionCoefficients() {
  }
}
