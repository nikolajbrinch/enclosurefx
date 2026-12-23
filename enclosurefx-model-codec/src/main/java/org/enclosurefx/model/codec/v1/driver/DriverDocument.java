package org.enclosurefx.model.codec.v1.driver;

import org.enclosurefx.model.codec.v1.math.ValueDocument;
import org.enclosurefx.model.codec.v1.parameters.ParameterValueDocument;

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
