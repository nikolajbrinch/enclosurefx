package org.enclosurefx.domain.enclosure;

import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Volume;

public sealed interface Enclosure permits SealedEnclosure, VentedEnclosure {

  ParameterValue<Volume> netVolume();

  EnclosureLosses losses();

  Enclosure withLosses(EnclosureLosses enclosureLosses);

  Enclosure withNetVolume(ParameterValue<Volume> netVolume);
}
