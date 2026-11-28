package org.enclosurefx.application.calculation;

import org.enclosurefx.math.fast.Decimal128;
import org.enclosurefx.math.function.Decimal128Evaluator;
import org.enclosurefx.math.function.ValueEvaluator;

public final class PrecisePrecisionStrategy implements PrecisionStrategy<Decimal128> {
  @Override
  public ValueEvaluator<Decimal128> evaluator() {
    return new Decimal128Evaluator(Decimal128.DEFAULT_SCALE);
  }
}
