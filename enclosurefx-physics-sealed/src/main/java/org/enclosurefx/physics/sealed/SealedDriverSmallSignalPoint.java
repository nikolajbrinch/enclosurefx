package org.enclosurefx.physics.sealed;

import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.physics.ResponsePoint;

public record SealedDriverSmallSignalPoint(Frequency frequency, SealedDriverSmallSignalState value) implements
    ResponsePoint<SealedDriverSmallSignalState> {

}
