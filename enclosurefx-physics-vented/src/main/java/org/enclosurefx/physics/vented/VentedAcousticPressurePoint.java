package org.enclosurefx.physics.vented;

import org.enclosurefx.domain.quantity.ComplexQuantity;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Pressure;
import org.enclosurefx.physics.ResponsePoint;

public record VentedAcousticPressurePoint(
    Frequency frequency,
    ComplexQuantity<Pressure> value
) implements ResponsePoint<ComplexQuantity<Pressure>> {

}
