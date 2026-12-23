package org.enclosurefx.physics.calculations;

import java.util.Optional;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.function.BigDecimalEvaluator;

/** Shared availability rules for input-driven response curves. */
public final class CalculationInputs {

  private static final BigDecimalEvaluator EVALUATOR = new BigDecimalEvaluator(DecimalMath.MC);

  private CalculationInputs() {
  }

  public static Optional<Voltage> voltage(LoudspeakerDesign design) {
    return design.signal().optional().flatMap(signal -> signal.voltage().optional());
  }

  public static boolean isZero(Voltage voltage) {
    return EVALUATOR.apply(voltage.volts()).signum() == 0;
  }
}
