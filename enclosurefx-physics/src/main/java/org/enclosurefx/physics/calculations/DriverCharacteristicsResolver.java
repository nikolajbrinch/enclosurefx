package org.enclosurefx.physics.calculations;

import org.enclosurefx.domain.driver.DriverCharacteristics;
import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.parameter.CalculatedValue;
import org.enclosurefx.domain.parameter.MissingValue;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.domain.quantity.Efficiency;
import org.enclosurefx.physics.formulas.AcousticConstants;
import org.enclosurefx.physics.formulas.DriverCharacteristicFormulas;

public final class DriverCharacteristicsResolver {

  public DriverCharacteristics resolve(ThieleSmallParameters parameters) {
    var efficiency = referenceEfficiency(parameters);

    var sensitivity = efficiency.map(DriverCharacteristicFormulas::sensitivity);

    var voltageSensitivity = sensitivity.optional()
        .flatMap(spl -> parameters.re().optional().map(re -> DriverCharacteristicFormulas.voltageSensitivity(spl, re)))
        .<ParameterValue<Decibel>>map(CalculatedValue::new).orElseGet(MissingValue::new);

    return new DriverCharacteristics(efficiency, sensitivity, voltageSensitivity);
  }

  private ParameterValue<Efficiency> referenceEfficiency(ThieleSmallParameters parameters) {
    var fs = parameters.fs().optional();
    var vas = parameters.vas().optional();
    var qes = parameters.qes().optional();

    if (fs.isEmpty() || vas.isEmpty() || qes.isEmpty()) {
      return new MissingValue<>();
    }

    return new CalculatedValue<>(
        DriverCharacteristicFormulas.referenceEfficiency(fs.get(), vas.get(), qes.get(), AcousticConstants.SPEED_OF_SOUND));
  }
}
