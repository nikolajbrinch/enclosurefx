package org.enclosurefx.driver.io.bundle.v1.driver;

import org.enclosurefx.driver.io.bundle.v1.math.ValueDocument;
import org.enclosurefx.driver.io.bundle.v1.parameters.ParameterValueDocument;

public record DriverDocument(
    String manufacturer,
    String model,
    boolean active,
    ParameterValueDocument<ValueDocument> nominalDiameter,
    ParameterValueDocument<ValueDocument> nominalImpedance,
    ThieleSmallParametersDocument parameters,
    DriverLimitsDocument limits,
    DriverCharacteristicsDocument characteristics
) {

}
