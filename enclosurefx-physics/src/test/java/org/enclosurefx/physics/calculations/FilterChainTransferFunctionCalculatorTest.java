package org.enclosurefx.physics.calculations;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.junit.jupiter.api.Test;

class FilterChainTransferFunctionCalculatorTest {

  private final DoubleEvaluator evaluator = new DoubleEvaluator();
  private final FilterChainTransferFunctionCalculator<Double> calculator = new FilterChainTransferFunctionCalculator<>(evaluator);

  @Test
  void shouldReturnUnityForEmptyFilterChain() {
    var result = calculator.calculate(List.of(), Frequency.hertz("1000"));

    assertEquals(1.0, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(0.0, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateSingleButterworthFilter() {
    var filter = new ButterworthFilter(FilterPass.LOW, FilterOrder.of(1), Frequency.hertz("1000"));
    var result = calculator.calculate(List.of(filter), Frequency.hertz("1000"));

    assertEquals(0.5, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(-0.5, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCascadeTwoFilters() {
    var filter = new ButterworthFilter(FilterPass.LOW, FilterOrder.of(1), Frequency.hertz("1000"));
    var result = calculator.calculate(List.of(filter, filter), Frequency.hertz("1000"));

    assertEquals(0.0, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(-0.5, evaluator.toDouble(result.imaginary()), 1e-12);
  }
}
