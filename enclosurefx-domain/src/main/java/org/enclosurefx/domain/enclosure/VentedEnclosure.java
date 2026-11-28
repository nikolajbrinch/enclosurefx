package org.enclosurefx.domain.enclosure;

import java.util.Objects;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;

public record VentedEnclosure(ParameterValue<Volume> netVolume,
                              EnclosureLosses losses,
                              ParameterValue<Frequency> tuning,
                              Port port,
                              ParameterValue<QFactor> qp) implements Enclosure {

  public VentedEnclosure {
    Objects.requireNonNull(netVolume);
    Objects.requireNonNull(losses);
    Objects.requireNonNull(tuning);
    Objects.requireNonNull(port);
    Objects.requireNonNull(qp);
  }

  /** Combined Qb uses ideal port loss in the equivalent leakage model. */
  public ParameterValue<QFactor> effectiveQp() {
    return losses.mode() == EnclosureLossMode.COMBINED
        ? org.enclosurefx.domain.parameter.Parameters.missing() : qp;
  }

  public VentedEnclosure withNetVolume(ParameterValue<Volume> netVolume) {
    return new VentedEnclosure(netVolume,
        losses,
        tuning,
        port,
        qp);
  }

  public VentedEnclosure withLosses(EnclosureLosses losses) {
    return new VentedEnclosure(netVolume,
        losses,
        tuning,
        port,
        qp);
  }

  public VentedEnclosure withTuning(ParameterValue<Frequency> tuning) {
    return new VentedEnclosure(netVolume,
        losses,
        tuning,
        port,
        qp);
  }

  public VentedEnclosure withPort(Port port) {
    return new VentedEnclosure(netVolume,
        losses,
        tuning,
        port,
        qp);
  }

  public VentedEnclosure withQp(ParameterValue<QFactor> qp) {
    return new VentedEnclosure(netVolume,
        losses,
        tuning,
        port,
        qp);
  }
}
