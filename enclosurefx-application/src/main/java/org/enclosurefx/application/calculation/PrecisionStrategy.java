package org.enclosurefx.application.calculation;

import org.enclosurefx.kernel.Kernel;
import org.enclosurefx.math.function.ValueEvaluator;

/** The generic type is captured while composing the calculation engine. */
public interface PrecisionStrategy<T> {
  ValueEvaluator<T> evaluator();

  default DesignCalculator createCalculator(Kernel kernel) {
    return new CalculationEngine<>(kernel, evaluator());
  }
}
