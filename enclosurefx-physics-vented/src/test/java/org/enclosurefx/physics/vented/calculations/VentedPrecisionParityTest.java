package org.enclosurefx.physics.vented.calculations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.calculations.FilterChainTransferFunctionCalculator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

/**
 * End-to-end regression for three curves that must work with all supported precision
 * modes. Reports failing backend and curve; no exceptions are suppressed.
 */
final class VentedPrecisionParityTest {
  private static final FrequencySweep SWEEP =
      new FrequencySweep(Frequency.hertz("5"), Frequency.hertz("20000"), 24);

  private record Curves(
      List<Double> response,
      List<Double> spl,
      List<Double> groupDelay) {}

  @Test
  void completeAudioSweepProducesResponseSplAndGroupDelayForAllBackends() {
    var reference = calculate("BigDecimal", new BigDecimalEvaluator(new MathContext(40)));
    var fast = calculate("Double", new DoubleEvaluator());
    var precise = calculate("BigDecimal(34)", new BigDecimalEvaluator(MathContext.DECIMAL128));

    assertMatching("Double", reference, fast);
    assertMatching("BigDecimal(34)", reference, precise);
  }

  private static <T> Curves calculate(String backend, ValueEvaluator<T> evaluator) {
    var source = TestDrivers.eighteenSound10NW650Supplied();
    var driver = new EffectiveDriver(source.parameters(), source.limits(), source.characteristics());
    var resolver = new EffectiveVentedEnclosureValuesResolver<>(new ThieleSmallResolver(), evaluator);
    var values = resolver.resolve(
        driver,
        Volume.litres("30"),
        Frequency.hertz("60"),
        Area.squareCentimetres("114"),
        new SuppliedValue<>(QFactor.of("70")),
        new SuppliedValue<>(QFactor.of("7")),
        new SuppliedValue<>(QFactor.of("60"))).orElseThrow();

    var sweepCalculator = new FrequencySweepCalculator<>(evaluator);
    var filters = new FilterChainTransferFunctionCalculator<>(evaluator);
    var smallSignalCalculator = new VentedDriverSmallSignalCalculator<>(evaluator);
    var enclosure = new VentedPhysicalTransferFunctionCalculator<>(
        smallSignalCalculator, sweepCalculator, evaluator);
    var system = new VentedSystemTransferFunctionCalculator<>(enclosure, filters, evaluator);
    var responseCalculator = new VentedFrequencyResponseCalculator<>(system, evaluator);
    var pressureCalculator = new VentedAcousticPressureCalculator<>(smallSignalCalculator, evaluator);
    var excitationCalculator = new DriverExcitationCalculator<>(filters, evaluator);
    var splCalculator = new VentedSplCalculator<>(
        pressureCalculator, responseCalculator, sweepCalculator, excitationCalculator, evaluator);
    var delayCalculator = new VentedGroupDelayCalculator<>(system, evaluator);

    List<Double> response = new ArrayList<>();
    List<Double> spl = new ArrayList<>();
    List<Double> groupDelay = new ArrayList<>();

    try {
      var points = responseCalculator.calculate(values, List.<Filter>of(), SWEEP).response().points();
      for (var point : points) {
        response.add(evaluator.toDouble(point.magnitude().decibels()));
      }
    } catch (RuntimeException error) {
      fail(backend + " Response failed: " + error, error);
    }

    try {
      var points = splCalculator.calculate(values, Voltage.volts("2.83"), List.<Filter>of(), SWEEP)
          .response().points();
      for (var point : points) {
        spl.add(evaluator.toDouble(point.spl().decibels()));
      }
    } catch (RuntimeException error) {
      fail(backend + " SPL failed: " + error, error);
    }

    try {
      var points = delayCalculator.calculate(values, List.<Filter>of(), SWEEP).response().points();
      for (var point : points) {
        groupDelay.add(evaluator.toDouble(point.value().seconds()));
      }
    } catch (RuntimeException error) {
      fail(backend + " Group delay failed: " + error, error);
    }

    return new Curves(response, spl, groupDelay);
  }

  private static void assertMatching(String name, Curves expected, Curves actual) {
    assertCurve(name + " Response (dB)", expected.response(), actual.response(), 0.05);
    assertCurve(name + " SPL (dB)", expected.spl(), actual.spl(), 0.05);
    assertCurve(name + " Group delay (s)", expected.groupDelay(), actual.groupDelay(), 0.0001);
  }

  private static void assertCurve(String label, List<Double> expected, List<Double> actual, double tolerance) {
    assertTrue(expected.size() > 100, label + ": reference sweep unexpectedly short");
    assertEquals(expected.size(), actual.size(), label + ": different sweep lengths");
    for (int i = 0; i < expected.size(); i++) {
      assertTrue(Double.isFinite(actual.get(i)), label + " sample " + i + " is not finite");
      assertEquals(expected.get(i), actual.get(i), tolerance,
          label + " sample " + i + " differs");
    }
  }
}
