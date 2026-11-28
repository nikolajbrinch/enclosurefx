package org.enclosurefx.domain.driver;

import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.NominalImpedance;

public record LoudspeakerDriver(
    String manufacturer,
    String model,
    boolean active,
    ParameterValue<Length> nominalDiameter,
    ParameterValue<NominalImpedance> nominalImpedance,
    ThieleSmallParameters parameters,
    DriverLimits limits,
    DriverCharacteristics characteristics
) implements Driver {

}
