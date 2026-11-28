package org.enclosurefx.physics;

import org.enclosurefx.domain.driver.DriverCharacteristics;
import org.enclosurefx.domain.driver.DriverLimits;
import org.enclosurefx.domain.driver.ThieleSmallParameters;

public record EffectiveDriver(ThieleSmallParameters parameters, DriverLimits limits, DriverCharacteristics characteristics) {

}
