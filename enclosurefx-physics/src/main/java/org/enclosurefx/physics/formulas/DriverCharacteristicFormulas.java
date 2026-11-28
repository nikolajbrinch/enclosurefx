package org.enclosurefx.physics.formulas;

import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.domain.quantity.Efficiency;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Velocity;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public final class DriverCharacteristicFormulas {

  private static final Value FOUR_PI_SQUARED = FormulaConstants.TWO_PI.pow(2);

  private static final Value REFERENCE_SPL_1W = Values.decimal("112.1");

  private static final Value REFERENCE_VOLTAGE = Values.decimal("2.83");

  private DriverCharacteristicFormulas() {
  }

  public static Efficiency referenceEfficiency(Frequency fs, Volume vas, QFactor qes, Velocity speedOfSound) {
    var efficiency = FOUR_PI_SQUARED.multiply(fs.hertz().pow(3)).multiply(vas.cubicMetres())
        .divide(speedOfSound.metresPerSecond().pow(3).multiply(qes.value()));

    return Efficiency.ratio(efficiency);
  }

  public static Decibel sensitivity(Efficiency efficiency) {
    return new Decibel(REFERENCE_SPL_1W.add(efficiency.ratio().log10().multiply(Values.of(10))));
  }

  public static Decibel voltageSensitivity(Decibel sensitivity, Resistance re) {
    var powerAtReferenceVoltage = REFERENCE_VOLTAGE.pow(2).divide(re.ohms());

    return new Decibel(sensitivity.decibels().add(powerAtReferenceVoltage.log10().multiply(Values.of(10))));
  }
}
