package org.enclosurefx.physics.vented;

import org.enclosurefx.physics.math.Complex;

public record VentedEnclosureNetworkState<T>(Complex<T> ventImpedance, Complex<T> boxImpedance) {

}
