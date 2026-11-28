package org.enclosurefx.physics.vented;

import org.enclosurefx.domain.quantity.ComplexQuantity;
import org.enclosurefx.domain.quantity.Current;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Velocity;
import org.enclosurefx.domain.quantity.VolumeVelocity;

public record VentedSmallSignalState(
    ComplexQuantity<Resistance> impedance,
    ComplexQuantity<Current> current,
    ComplexQuantity<Velocity> driverVelocity,
    ComplexQuantity<VolumeVelocity> driverVolumeVelocity,
    ComplexQuantity<Velocity> portVelocity,
    ComplexQuantity<VolumeVelocity> portVolumeVelocity,
    ComplexQuantity<VolumeVelocity> leakageVolumeVelocity,
    Length excursion
) {

}
