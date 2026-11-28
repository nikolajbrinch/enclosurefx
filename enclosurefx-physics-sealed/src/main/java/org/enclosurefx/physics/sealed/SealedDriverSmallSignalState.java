package org.enclosurefx.physics.sealed;

import org.enclosurefx.domain.quantity.ComplexQuantity;
import org.enclosurefx.domain.quantity.Current;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Velocity;

public record SealedDriverSmallSignalState(ComplexQuantity<Resistance> impedance, ComplexQuantity<Current> current,
                                           ComplexQuantity<Velocity> velocity, Length excursion) {

}
