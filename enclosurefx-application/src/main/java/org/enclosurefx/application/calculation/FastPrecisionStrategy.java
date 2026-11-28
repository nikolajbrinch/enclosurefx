package org.enclosurefx.application.calculation;

import org.enclosurefx.math.function.DoubleEvaluator;
import org.enclosurefx.math.function.ValueEvaluator;

public final class FastPrecisionStrategy implements PrecisionStrategy<Double> {
  @Override
  public ValueEvaluator<Double> evaluator() {
    return new DoubleEvaluator();
  }
}
