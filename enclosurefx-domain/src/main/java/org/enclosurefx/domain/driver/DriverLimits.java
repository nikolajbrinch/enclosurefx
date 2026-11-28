package org.enclosurefx.domain.driver;

import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Power;

public record DriverLimits(ParameterValue<Length> xmax,
                           ParameterValue<Power> aesPower,
                           ParameterValue<Power> programPower
) {

}
