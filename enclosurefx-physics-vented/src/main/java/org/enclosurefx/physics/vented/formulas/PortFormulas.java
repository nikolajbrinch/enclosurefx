package org.enclosurefx.physics.vented.formulas;

import static org.enclosurefx.physics.formulas.FormulaConstants.TWO_PI;

import org.enclosurefx.domain.port.EndCorrectionCoefficient;
import org.enclosurefx.math.Values;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Velocity;
import org.enclosurefx.domain.quantity.Volume;

public final class PortFormulas {

  private PortFormulas() {
  }

  public static Length effectiveLength(
      Length physicalLength,
      Area portArea,
      EndCorrectionCoefficient coefficient
  ) {
    // End-correction coefficients are referenced to the port diameter,
    // not sqrt(area). For non-circular openings this is the diameter of
    // the equivalent-area circle (an approximation, not a slot-port model).
    var correction = portArea.squareMetres()
        .multiply(4)
        .divide(Values.PI)
        .sqrt()
        .multiply(coefficient.value());

    return new Length(
        physicalLength.metres()
            .add(correction)
    );
  }

  public static Length physicalLength(
      Length effectiveLength,
      Area portArea,
      EndCorrectionCoefficient coefficient
  ) {
    // End-correction coefficients are referenced to the port diameter,
    // not sqrt(area). For non-circular openings this is the diameter of
    // the equivalent-area circle (an approximation, not a slot-port model).
    var correction = portArea.squareMetres()
        .multiply(4)
        .divide(Values.PI)
        .sqrt()
        .multiply(coefficient.value());

    return new Length(
        effectiveLength.metres()
            .subtract(correction)
    );
  }

  public static Frequency tuningFrequency(
      Volume enclosureVolume,
      Area portArea,
      Length effectivePortLength,
      Velocity speedOfSound
  ) {
    var ratio = portArea.squareMetres()
        .divide(
            enclosureVolume.cubicMetres()
                .multiply(effectivePortLength.metres())
        );

    return new Frequency(
        speedOfSound.metresPerSecond()
            .divide(TWO_PI)
            .multiply(ratio.sqrt())
    );
  }

  public static Length requiredEffectiveLength(
      Volume enclosureVolume,
      Area portArea,
      Frequency tuningFrequency,
      Velocity speedOfSound
  ) {
    var angularFrequency = TWO_PI
        .multiply(tuningFrequency.hertz());

    return new Length(
        speedOfSound.metresPerSecond()
            .pow(2)
            .multiply(portArea.squareMetres())
            .divide(
                angularFrequency
                    .pow(2)
                    .multiply(enclosureVolume.cubicMetres())
            )
    );
  }

  public static Length requiredPhysicalLength(
      Volume enclosureVolume,
      Area portArea,
      Frequency tuningFrequency,
      Velocity speedOfSound,
      EndCorrectionCoefficient coefficient
  ) {
    return physicalLength(
        requiredEffectiveLength(
            enclosureVolume,
            portArea,
            tuningFrequency,
            speedOfSound
        ),
        portArea,
        coefficient
    );
  }
}
