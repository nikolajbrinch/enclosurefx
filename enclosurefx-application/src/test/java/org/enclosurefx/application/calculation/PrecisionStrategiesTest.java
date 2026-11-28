package org.enclosurefx.application.calculation;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import java.math.BigDecimal;
import org.enclosurefx.application.settings.CalculationPrecision;
import org.enclosurefx.kernel.Kernel;
import org.enclosurefx.math.fast.Decimal128;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.function.Decimal128Evaluator;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.junit.jupiter.api.Test;

final class PrecisionStrategiesTest {
  @Test
  void eachStrategyHasItsExpectedNumericBackend() {
    assertInstanceOf(DoubleEvaluator.class, new FastPrecisionStrategy().evaluator());
    assertInstanceOf(Decimal128Evaluator.class, new PrecisePrecisionStrategy().evaluator());
    assertInstanceOf(BigDecimalEvaluator.class, new UltraPrecisePrecisionStrategy().evaluator());
    assertNotNull(new PrecisePrecisionStrategy().evaluator().one());
    assertNotNull(new UltraPrecisePrecisionStrategy().evaluator().one());
  }

  @Test
  void eachPrecisionBuildsTheSameNonGenericCalculationBoundary() {
    try (var kernel = Kernel.create()) {
      for (var precision : CalculationPrecision.values()) {
        assertInstanceOf(DesignCalculator.class, PrecisionStrategies.create(precision, kernel));
      }
    }
  }
}
