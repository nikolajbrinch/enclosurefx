package org.enclosurefx.serialization.v1.driver;

import org.enclosurefx.serialization.v1.math.ValueDocument;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocument;

public record DriverCharacteristicsDocument(
    ParameterValueDocument<ValueDocument> referenceEfficiency,
    ParameterValueDocument<ValueDocument> sensitivity,
    ParameterValueDocument<ValueDocument> voltageSensitivity) {

}
