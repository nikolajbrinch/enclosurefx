package org.enclosurefx.physics.calculations;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.filter.LinkwitzRileyFilter;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.junit.jupiter.api.Test;

public class LinkwitzRileyTransferFunctionCalculatorTest {

  private final DoubleEvaluator evaluator = new DoubleEvaluator();

  @Test
  void shouldCalculateFourthOrderLowPassAtCutoff() {
    var calculator = new LinkwitzRileyTransferFunctionCalculator<>(evaluator);
    var filter = new LinkwitzRileyFilter(FilterPass.LOW, FilterOrder.of(4), Frequency.hertz("1000"));
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(-0.5, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(0.0, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateSecondOrderLowPassAtCutoff() {
    assertTransferAtCutoff(2, FilterPass.LOW, 0.0, -0.5);
  }

  @Test
  void shouldCalculateSecondOrderHighPassAtCutoff() {
    assertTransferAtCutoff(2, FilterPass.HIGH, 0.0, 0.5);
  }

  @Test
  void shouldCalculateFourthOrderHighPassAtCutoff() {
    assertTransferAtCutoff(4, FilterPass.HIGH, -0.5, 0.0);
  }

  @Test
  void shouldCalculateSixthOrderLowPassAtCutoff() {
    assertTransferAtCutoff(6, FilterPass.LOW, 0.0, 0.5);
  }

  @Test
  void shouldCalculateSixthOrderHighPassAtCutoff() {
    assertTransferAtCutoff(6, FilterPass.HIGH, 0.0, -0.5);
  }

  @Test
  void shouldCalculateEighthOrderLowPassAtCutoff() {
    assertTransferAtCutoff(8, FilterPass.LOW, 0.5, 0.0);
  }

  @Test
  void shouldCalculateEighthOrderHighPassAtCutoff() {
    assertTransferAtCutoff(8, FilterPass.HIGH, 0.5, 0.0);
  }

  private void assertTransferAtCutoff(int order, FilterPass pass, double expectedReal, double expectedImaginary) {
    var calculator = new LinkwitzRileyTransferFunctionCalculator<>(evaluator);
    var cutoff = Frequency.hertz("1000");
    var filter = new LinkwitzRileyFilter(pass, FilterOrder.of(order), cutoff);
    var result = calculator.calculate(filter, cutoff);

    assertEquals(expectedReal, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(expectedImaginary, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateFourthOrderMagnitudeAwayFromCutoff() {
    var calculator = new LinkwitzRileyTransferFunctionCalculator<>(evaluator);
    var cutoff = Frequency.hertz("1000");

    for (var frequency : new String[]{"500", "2000"}) {
      var f = Frequency.hertz(frequency);
      var ratio = Double.parseDouble(frequency) / 1000.0;

      for (var pass : FilterPass.values()) {
        var filter = new LinkwitzRileyFilter(
            pass,
            FilterOrder.of(4),
            cutoff);

        var result = calculator.calculate(filter, f);

        var magnitude = Math.hypot(
            evaluator.toDouble(result.real()),
            evaluator.toDouble(result.imaginary()));

        var expected = switch (pass) {
          case LOW -> 1.0 / (1.0 + Math.pow(ratio, 4));
          case HIGH -> 1.0 / (1.0 + Math.pow(1.0 / ratio, 4));
        };

        assertEquals(expected, magnitude, 1e-12);
      }
    }
  }
}
