package org.enclosurefx.physics;

import org.enclosurefx.physics.math.Complex;

public record DriverElectromechanicalState<T>(Complex<T> mechanicalImpedance, Complex<T> electricalImpedance, Complex<T> current,
                                              Complex<T> driverVelocity) {

}
