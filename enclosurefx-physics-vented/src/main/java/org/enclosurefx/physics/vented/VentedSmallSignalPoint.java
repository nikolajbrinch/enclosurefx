package org.enclosurefx.physics.vented;

import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.physics.ResponsePoint;

public record VentedSmallSignalPoint(Frequency frequency, VentedSmallSignalState value) implements ResponsePoint<VentedSmallSignalState> {

}
