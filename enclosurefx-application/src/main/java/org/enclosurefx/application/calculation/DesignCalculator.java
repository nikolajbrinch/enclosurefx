package org.enclosurefx.application.calculation;

import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.physics.calculations.DesignCalculation;

/** Numeric-type-independent boundary consumed by application/UI. */
public interface DesignCalculator {
  DesignCalculation calculate(LoudspeakerDesign design);
}
