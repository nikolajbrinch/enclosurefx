package org.enclosurefx.application.calculation;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.function.ValueEvaluator;

public final class UltraPrecisePrecisionStrategy implements PrecisionStrategy<BigDecimal> {
  private static final MathContext CONTEXT = new MathContext(40, RoundingMode.HALF_EVEN);

  @Override
  public ValueEvaluator<BigDecimal> evaluator() {
    return new BigDecimalEvaluator(CONTEXT);
  }
}
