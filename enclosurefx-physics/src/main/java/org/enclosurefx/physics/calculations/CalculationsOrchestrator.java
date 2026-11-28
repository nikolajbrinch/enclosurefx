package org.enclosurefx.physics.calculations;

import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;

public interface CalculationsOrchestrator<T> {

  public DesignCalculation calculate(LoudspeakerDesign design);
}
