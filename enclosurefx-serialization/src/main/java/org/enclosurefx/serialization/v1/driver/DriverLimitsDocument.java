package org.enclosurefx.serialization.v1.driver;


import org.enclosurefx.serialization.v1.math.ValueDocument;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocument;

public record DriverLimitsDocument(
    ParameterValueDocument<ValueDocument> xmax,
    ParameterValueDocument<ValueDocument> aesPower,
    ParameterValueDocument<ValueDocument> programPower
) {

}
