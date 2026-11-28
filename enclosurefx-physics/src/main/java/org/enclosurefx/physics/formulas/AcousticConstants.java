package org.enclosurefx.physics.formulas;

import org.enclosurefx.domain.quantity.Density;
import org.enclosurefx.domain.quantity.Pressure;
import org.enclosurefx.domain.quantity.Velocity;

public final class AcousticConstants {

  public static final Velocity SPEED_OF_SOUND =
      Velocity.metresPerSecond("343");

  public static final Density AIR_DENSITY =
      Density.kilogramsPerCubicMetre("1.2041");

  public static final Pressure REFERENCE_SOUND_PRESSURE =
      Pressure.pascals("0.00002");

  private AcousticConstants() {
  }
}
