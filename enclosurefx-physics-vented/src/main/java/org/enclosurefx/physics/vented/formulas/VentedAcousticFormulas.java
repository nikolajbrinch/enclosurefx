package org.enclosurefx.physics.vented.formulas;

import org.enclosurefx.physics.math.Complex;
import org.enclosurefx.physics.math.ComplexMath;

public final class VentedAcousticFormulas {

  private VentedAcousticFormulas() {
  }

  public static <T> Complex<T> acousticVolumeVelocity(ComplexMath<T> complexMath, Complex<T> driverVolumeVelocity,
      Complex<T> portVolumeVelocity) {

    return complexMath.subtract(driverVolumeVelocity, portVolumeVelocity);
  }

  public static <T> Complex<T> totalBoundaryVolumeVelocity(ComplexMath<T> complexMath, Complex<T> driverVolumeVelocity,
      Complex<T> portVolumeVelocity, Complex<T> leakageVolumeVelocity) {

    return complexMath.subtract(complexMath.subtract(driverVolumeVelocity, portVolumeVelocity), leakageVolumeVelocity);
  }

}
