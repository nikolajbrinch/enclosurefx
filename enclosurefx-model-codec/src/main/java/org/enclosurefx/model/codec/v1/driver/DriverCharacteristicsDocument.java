package org.enclosurefx.model.codec.v1.driver;

import org.enclosurefx.model.codec.v1.math.ValueDocument;
import org.enclosurefx.model.codec.v1.parameters.ParameterValueDocument;

public record DriverCharacteristicsDocument(
    ParameterValueDocument<ValueDocument> referenceEfficiency,
    ParameterValueDocument<ValueDocument> sensitivity,
    ParameterValueDocument<ValueDocument> voltageSensitivity) {

}
