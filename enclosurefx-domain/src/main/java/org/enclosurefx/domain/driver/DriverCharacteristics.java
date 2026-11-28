package org.enclosurefx.domain.driver;

import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.domain.quantity.Efficiency;

public record DriverCharacteristics(
    ParameterValue<Efficiency> referenceEfficiency,
    ParameterValue<Decibel> sensitivity,
    ParameterValue<Decibel> voltageSensitivity
) {
}
