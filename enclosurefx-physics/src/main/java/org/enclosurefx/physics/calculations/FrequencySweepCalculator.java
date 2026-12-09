package org.enclosurefx.physics.calculations;

import java.util.List;
import java.util.Objects;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;

/** Adapter to the shared frequency sweep generation contract. */
public final class FrequencySweepCalculator<T> {

  private final ValueEvaluator<T> evaluator;

  public FrequencySweepCalculator(ValueEvaluator<T> evaluator) {
    this.evaluator = Objects.requireNonNull(evaluator);
  }

  public List<Frequency> calculate(FrequencySweep sweep) {
    return Objects.requireNonNull(sweep).frequencies(evaluator);
  }
}
