package org.enclosurefx.application.calculation;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import java.math.BigDecimal;
import org.enclosurefx.application.settings.CalculationPrecision;
import org.enclosurefx.kernel.Kernel;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.junit.jupiter.api.Test;

final class PrecisionStrategiesTest {
  @Test
  void eachStrategyHasItsExpectedNumericBackend() {
    assertInstanceOf(DoubleEvaluator.class, new FastPrecisionStrategy().evaluator());
    assertInstanceOf(BigDecimalEvaluator.class, new PrecisePrecisionStrategy().evaluator());
    assertInstanceOf(BigDecimalEvaluator.class, new UltraPrecisePrecisionStrategy().evaluator());
    assertNotNull(new PrecisePrecisionStrategy().evaluator().one());
    var precise = new PrecisePrecisionStrategy().evaluator();
    var ultra = new UltraPrecisePrecisionStrategy().evaluator();
    org.junit.jupiter.api.Assertions.assertEquals(34,
        precise.divide(precise.one(), precise.fromInt(7)).precision());
    org.junit.jupiter.api.Assertions.assertEquals(40,
        ultra.divide(ultra.one(), ultra.fromInt(7)).precision());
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
