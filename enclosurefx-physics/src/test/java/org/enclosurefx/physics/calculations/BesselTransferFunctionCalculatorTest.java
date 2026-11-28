package org.enclosurefx.physics.calculations;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.enclosurefx.domain.filter.BesselFilter;
import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.junit.jupiter.api.Test;

class BesselTransferFunctionCalculatorTest {

  private static final double TOLERANCE = 1e-12;

  private final DoubleEvaluator evaluator = new DoubleEvaluator();

  private final BesselTransferFunctionCalculator<Double> calculator =
      new BesselTransferFunctionCalculator<>(evaluator);

  @Test
  void shouldCalculateFirstOrderLowPassAtCutoff() {
    var filter = filter(FilterPass.LOW, 1);

    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(0.5, evaluator.toDouble(result.real()), TOLERANCE);
    assertEquals(-0.5, evaluator.toDouble(result.imaginary()), TOLERANCE);
  }

  @Test
  void shouldCalculateFirstOrderHighPassAtCutoff() {
    var filter = filter(FilterPass.HIGH, 1);

    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(0.5, evaluator.toDouble(result.real()), TOLERANCE);
    assertEquals(0.5, evaluator.toDouble(result.imaginary()), TOLERANCE);
  }

  @Test
  void shouldHaveMinusThreeDbAtCutoffForAllOrders() {
    for (var order = 1; order <= 8; order++) {
      for (var pass : FilterPass.values()) {
        var filter = filter(pass, order);

        var result = calculator.calculate(
            filter,
            Frequency.hertz("1000"));

        var magnitude = magnitude(result);

        assertEquals(
            1.0 / Math.sqrt(2.0),
            magnitude,
            TOLERANCE,
            "Order " + order + ", pass " + pass);
      }
    }
  }

  @Test
  void lowPassShouldHaveUnityGainAtZeroFrequency() {
    for (var order = 1; order <= 8; order++) {
      var result = calculator.calculate(
          filter(FilterPass.LOW, order),
          Frequency.hertz("0"));

      assertEquals(1.0, evaluator.toDouble(result.real()), TOLERANCE);
      assertEquals(0.0, evaluator.toDouble(result.imaginary()), TOLERANCE);
    }
  }

  @Test
  void highPassShouldHaveZeroGainAtZeroFrequency() {
    for (var order = 1; order <= 8; order++) {
      var result = calculator.calculate(
          filter(FilterPass.HIGH, order),
          Frequency.hertz("0"));

      assertEquals(0.0, magnitude(result), TOLERANCE);
    }
  }

  @Test
  void lowPassShouldAttenuateAboveCutoff() {
    for (var order = 1; order <= 8; order++) {
      var filter = filter(FilterPass.LOW, order);

      var below = magnitude(calculator.calculate(
          filter, Frequency.hertz("500")));

      var above = magnitude(calculator.calculate(
          filter, Frequency.hertz("2000")));

      org.junit.jupiter.api.Assertions.assertTrue(
          below > above,
          "Order " + order);
    }
  }

  @Test
  void highPassShouldAttenuateBelowCutoff() {
    for (var order = 1; order <= 8; order++) {
      var filter = filter(FilterPass.HIGH, order);

      var below = magnitude(calculator.calculate(
          filter, Frequency.hertz("500")));

      var above = magnitude(calculator.calculate(
          filter, Frequency.hertz("2000")));

      org.junit.jupiter.api.Assertions.assertTrue(
          below < above,
          "Order " + order);
    }
  }

  @Test
  void lowPassAndHighPassShouldHaveMatchingMagnitudesAtReciprocalFrequencies() {
    for (var order = 1; order <= 8; order++) {
      var lowPass = filter(FilterPass.LOW, order);
      var highPass = filter(FilterPass.HIGH, order);

      var low = calculator.calculate(
          lowPass,
          Frequency.hertz("500"));

      var high = calculator.calculate(
          highPass,
          Frequency.hertz("2000"));

      assertEquals(
          magnitude(low),
          magnitude(high),
          TOLERANCE,
          "Order " + order);
    }
  }

  @Test
  void fourthOrderLowPassShouldHaveExpectedMagnitudeAtHalfCutoff() {
    var result = calculator.calculate(
        filter(FilterPass.LOW, 4),
        Frequency.hertz("500"));

    assertEquals(
        0.922028053233,
        magnitude(result),
        1e-12);
  }

  private BesselFilter filter(FilterPass pass, int order) {
    return new BesselFilter(
        pass,
        FilterOrder.of(order),
        Frequency.hertz("1000"));
  }

  private double magnitude(org.enclosurefx.math.ComplexValue value) {
    return Math.hypot(
        evaluator.toDouble(value.real()),
        evaluator.toDouble(value.imaginary()));
  }
}
