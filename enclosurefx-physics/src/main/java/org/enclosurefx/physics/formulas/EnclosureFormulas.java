package org.enclosurefx.physics.formulas;

import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Compliance;
import org.enclosurefx.domain.quantity.Volume;

public class EnclosureFormulas {

  private EnclosureFormulas() {

  }

  /**
   * Box acoustic compliance referred to the driver's mechanical side.
   * <p>
   * Cb = Vb / (rho * c² * Sd²)
   */
  public static Compliance boxCompliance(Volume enclosureVolume, Area sd) {
    return new Compliance(enclosureVolume.cubicMetres().divide(
        AcousticConstants.AIR_DENSITY.kilogramsPerCubicMetre().multiply(AcousticConstants.SPEED_OF_SOUND.metresPerSecond().pow(2))
            .multiply(sd.squareMetres().pow(2))));
  }

  /**
   * Parallel combination of driver suspension and box compliance.
   * <p>
   * 1 / Ctotal = 1 / Cms + 1 / Cb
   */
  public static Compliance combinedCompliance(Compliance cms, Compliance boxCompliance) {
    return new Compliance(cms.metresPerNewton().reciprocal().add(boxCompliance.metresPerNewton().reciprocal()).reciprocal());
  }
}
