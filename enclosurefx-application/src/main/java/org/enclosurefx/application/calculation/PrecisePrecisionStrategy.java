package org.enclosurefx.application.calculation;

import java.math.BigDecimal;
import java.math.MathContext;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.function.ValueEvaluator;

/** IEEE 754 decimal128 precision (34 decimal digits) via BigDecimal. */
public final class PrecisePrecisionStrategy implements PrecisionStrategy<BigDecimal> {
  @Override
  public ValueEvaluator<BigDecimal> evaluator() {
    return new BigDecimalEvaluator(MathContext.DECIMAL128);
  }
}
