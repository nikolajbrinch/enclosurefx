package org.enclosurefx.physics.calculations;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.junit.jupiter.api.Test;

public class ButterworthTransferFunctionCalculatorTest {

  private final DoubleEvaluator evaluator = new DoubleEvaluator();

  @Test
  void shouldCalculateFirstOrderLowPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var cutoff = Frequency.hertz("1000");
    var filter = new ButterworthFilter(FilterPass.LOW, FilterOrder.of(1), cutoff);
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(0.5, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(-0.5, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateFirstOrderHighPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var cutoff = Frequency.hertz("1000");
    var filter = new ButterworthFilter(FilterPass.HIGH, FilterOrder.of(1), cutoff);
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(0.5, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(0.5, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateSecondOrderLowPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var cutoff = Frequency.hertz("1000");
    var filter = new ButterworthFilter(FilterPass.LOW, FilterOrder.of(2), cutoff);
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(0.0, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(-1.0 / Math.sqrt(2.0), evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateSecondOrderHighPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var cutoff = Frequency.hertz("1000");
    var filter = new ButterworthFilter(FilterPass.HIGH, FilterOrder.of(2), cutoff);
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(0.0, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(1.0 / Math.sqrt(2.0), evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateThirdOrderLowPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var cutoff = Frequency.hertz("1000");
    var filter = new ButterworthFilter(FilterPass.LOW, FilterOrder.of(3), cutoff);
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(-0.5, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(-0.5, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateThirdOrderHighPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var cutoff = Frequency.hertz("1000");
    var filter = new ButterworthFilter(FilterPass.HIGH, FilterOrder.of(3), cutoff);
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(-0.5, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(0.5, evaluator.toDouble(result.imaginary()), 1e-12);
  }


  @Test
  void shouldCalculateFourthOrderLowPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var cutoff = Frequency.hertz("1000");
    var filter = new ButterworthFilter(FilterPass.LOW, FilterOrder.of(4), cutoff);
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(-1.0 / Math.sqrt(2.0), evaluator.toDouble(result.real()), 1e-12);

    assertEquals(0.0, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateFifthOrderLowPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var filter = new ButterworthFilter(FilterPass.LOW, FilterOrder.of(5), Frequency.hertz("1000"));
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(-0.5, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(0.5, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateFifthOrderHighPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var filter = new ButterworthFilter(FilterPass.HIGH, FilterOrder.of(5), Frequency.hertz("1000"));
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(-0.5, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(-0.5, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateSixthOrderLowPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var filter = new ButterworthFilter(FilterPass.LOW, FilterOrder.of(6), Frequency.hertz("1000"));
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(0.0, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(1.0 / Math.sqrt(2.0), evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateSixthOrderHighPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var filter = new ButterworthFilter(FilterPass.HIGH, FilterOrder.of(6), Frequency.hertz("1000"));
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(0.0, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(-1.0 / Math.sqrt(2.0), evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateSeventhOrderLowPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var filter = new ButterworthFilter(FilterPass.LOW, FilterOrder.of(7), Frequency.hertz("1000"));
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(0.5, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(0.5, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateSeventhOrderHighPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var filter = new ButterworthFilter(FilterPass.HIGH, FilterOrder.of(7), Frequency.hertz("1000"));
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(0.5, evaluator.toDouble(result.real()), 1e-12);

    assertEquals(-0.5, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateEighthOrderLowPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var filter = new ButterworthFilter(FilterPass.LOW, FilterOrder.of(8), Frequency.hertz("1000"));
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(1.0 / Math.sqrt(2.0), evaluator.toDouble(result.real()), 1e-12);

    assertEquals(0.0, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateEighthOrderHighPassAtCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var filter = new ButterworthFilter(FilterPass.HIGH, FilterOrder.of(8), Frequency.hertz("1000"));
    var result = calculator.calculate(filter, Frequency.hertz("1000"));

    assertEquals(1.0 / Math.sqrt(2.0), evaluator.toDouble(result.real()), 1e-12);

    assertEquals(0.0, evaluator.toDouble(result.imaginary()), 1e-12);
  }

  @Test
  void shouldCalculateEighthOrderLowPassBelowCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var filter = new ButterworthFilter(FilterPass.LOW, FilterOrder.of(8), Frequency.hertz("1000"));
    var result = calculator.calculate(filter, Frequency.hertz("500"));
    var real = evaluator.toDouble(result.real());
    var imaginary = evaluator.toDouble(result.imaginary());
    var magnitude = Math.hypot(real, imaginary);

    assertEquals(1.0 / Math.sqrt(1.0 + Math.pow(0.5, 16)), magnitude, 1e-12);
  }

  @Test
  void shouldCalculateEighthOrderLowPassAboveCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var filter = new ButterworthFilter(FilterPass.LOW, FilterOrder.of(8), Frequency.hertz("1000"));
    var result = calculator.calculate(filter, Frequency.hertz("2000"));
    var real = evaluator.toDouble(result.real());
    var imaginary = evaluator.toDouble(result.imaginary());
    var magnitude = Math.hypot(real, imaginary);

    assertEquals(1.0 / Math.sqrt(1.0 + Math.pow(2.0, 16)), magnitude, 1e-12);
  }

  @Test
  void shouldCalculateEighthOrderHighPassBelowCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var filter = new ButterworthFilter(
        FilterPass.HIGH,
        FilterOrder.of(8),
        Frequency.hertz("1000"));

    var result = calculator.calculate(filter, Frequency.hertz("500"));

    var magnitude = Math.hypot(
        evaluator.toDouble(result.real()),
        evaluator.toDouble(result.imaginary()));

    assertEquals(
        1.0 / Math.sqrt(1.0 + Math.pow(2.0, 16)),
        magnitude,
        1e-12);
  }

  @Test
  void shouldCalculateEighthOrderHighPassAboveCutoff() {
    var calculator = new ButterworthTransferFunctionCalculator<>(evaluator);
    var filter = new ButterworthFilter(
        FilterPass.HIGH,
        FilterOrder.of(8),
        Frequency.hertz("1000"));

    var result = calculator.calculate(filter, Frequency.hertz("2000"));

    var magnitude = Math.hypot(
        evaluator.toDouble(result.real()),
        evaluator.toDouble(result.imaginary()));

    assertEquals(
        1.0 / Math.sqrt(1.0 + Math.pow(0.5, 16)),
        magnitude,
        1e-12);
  }}
