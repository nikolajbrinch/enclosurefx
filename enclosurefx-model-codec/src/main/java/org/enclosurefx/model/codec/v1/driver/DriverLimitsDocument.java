package org.enclosurefx.model.codec.v1.driver;


import org.enclosurefx.model.codec.v1.math.ValueDocument;
import org.enclosurefx.model.codec.v1.parameters.ParameterValueDocument;

public record DriverLimitsDocument(
    ParameterValueDocument<ValueDocument> xmax,
    ParameterValueDocument<ValueDocument> aesPower,
    ParameterValueDocument<ValueDocument> programPower
) {

}
