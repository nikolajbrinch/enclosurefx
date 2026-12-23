package org.enclosurefx.driver.io.bundle.v1.driver;


import org.enclosurefx.driver.io.bundle.v1.math.ValueDocument;
import org.enclosurefx.driver.io.bundle.v1.parameters.ParameterValueDocument;

public record DriverLimitsDocument(
    ParameterValueDocument<ValueDocument> xmax,
    ParameterValueDocument<ValueDocument> aesPower,
    ParameterValueDocument<ValueDocument> programPower
) {

}
