package org.enclosurefx.serialization.v1.driver;

import org.enclosurefx.serialization.v1.math.ValueDocument;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocument;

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
