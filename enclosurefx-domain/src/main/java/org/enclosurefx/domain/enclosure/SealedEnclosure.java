package org.enclosurefx.domain.enclosure;

import java.util.Objects;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Volume;

public record SealedEnclosure(ParameterValue<Volume> netVolume, EnclosureLosses losses) implements Enclosure {

  public SealedEnclosure {
    Objects.requireNonNull(netVolume);
    Objects.requireNonNull(losses);
  }

  public SealedEnclosure withNetVolume(ParameterValue<Volume> netVolume) {
    return new SealedEnclosure(netVolume, losses);
  }

  public SealedEnclosure withLosses(EnclosureLosses losses) {
    return new SealedEnclosure(netVolume, losses);
  }
}
