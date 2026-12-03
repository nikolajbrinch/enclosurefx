package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.enclosurefx.test.math.TestMath.assertValueCloseTo;

import java.math.BigDecimal;
import java.util.List;
import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Values;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.calculations.FilterChainTransferFunctionCalculator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

class VentedCurrentCalculatorTest {

  private static final String TOLERANCE = "1E-15";

  private final ValueEvaluator<BigDecimal> evaluator =
      EVALUATOR;

  private final VentedDriverSmallSignalCalculator<BigDecimal>
      smallSignalCalculator =
      new VentedDriverSmallSignalCalculator<>(EVALUATOR);

  private final FrequencySweepCalculator<BigDecimal> sweepCalculator =
      new FrequencySweepCalculator<>(EVALUATOR);

  private final FilterChainTransferFunctionCalculator<BigDecimal> filterChainCalculator =
      new FilterChainTransferFunctionCalculator<>(EVALUATOR);

  private final DriverExcitationCalculator<BigDecimal> driverExcitationCalculator =
      new DriverExcitationCalculator<>(filterChainCalculator, EVALUATOR);

  private final VentedCurrentCalculator<BigDecimal> currentCalculator =
      new VentedCurrentCalculator<>(
          smallSignalCalculator,
          driverExcitationCalculator,
          sweepCalculator,
          EVALUATOR);

  private final VentedPowerCalculator<BigDecimal> powerCalculator =
      new VentedPowerCalculator<>(
          smallSignalCalculator,
          driverExcitationCalculator,
          sweepCalculator,
          EVALUATOR);

  private final VentedImpedanceCalculator<BigDecimal> impedanceCalculator =
      new VentedImpedanceCalculator<>(
          smallSignalCalculator,
          sweepCalculator,
          EVALUATOR);

  private final EffectiveVentedEnclosureValues<BigDecimal> values =
      createValues();

  private final FrequencySweep sweep =
      new FrequencySweep(
          Frequency.hertz("100"),
          Frequency.hertz("100"),
          1);

  private static final Filter BW4_HIGH_PASS = new ButterworthFilter(
      FilterPass.HIGH,
      FilterOrder.of(4),
      Frequency.hertz("43"));

  @Test
  void currentShouldFollowOhmsLaw() {
    var voltage = Voltage.volts("10");

    var current = currentCalculator.calculate(
        values,
        voltage,
        List.of(),
        sweep
    );

    var impedance = impedanceCalculator.calculate(
        values,
        voltage,
        sweep
    );

    for (int i = 0; i < current.response().points().size(); i++) {
      var currentPoint = current.response().points().get(i);
      var impedancePoint = impedance.response().points().get(i);

      var expected = Values.decimal("10.0").divide(impedancePoint.value().ohms());
      var actual = currentPoint.value().amperes();

      assertValueCloseTo(
          expected,
          actual,
          TOLERANCE);

    }
  }

  @Test
  void currentShouldScaleLinearlyWithVoltage() {
    var low = currentCalculator.calculate(
        values, Voltage.volts("5"), List.of(), sweep);

    var high = currentCalculator.calculate(
        values, Voltage.volts("10"), List.of(), sweep);

    for (int i = 0; i < low.response().points().size(); i++) {
      var expected = low.response().points().get(i)
          .current().amperes().multiply(Values.decimal("2"));

      var actual = high.response().points().get(i)
          .current().amperes();

      assertValueCloseTo(
          expected, actual, TOLERANCE);
    }
  }

  @Test
  void powerShouldScaleQuadraticallyWithVoltage() {
    var low = powerCalculator.calculate(
        values, Voltage.volts("5"), List.of(), sweep);

    var high = powerCalculator.calculate(
        values, Voltage.volts("10"), List.of(), sweep);

    for (int i = 0; i < low.response().points().size(); i++) {
      var expected = low.response().points().get(i)
          .power().watts().multiply(Values.decimal("4"));

      var actual = high.response().points().get(i)
          .power().watts();

      assertValueCloseTo(expected, actual, TOLERANCE);
    }
  }

  @Test
  void butterworthHighPassShouldReduceCurrentAtCutoff() {
    var voltage = Voltage.volts("10");

    var cutoffSweep = new FrequencySweep(
        Frequency.hertz("43"),
        Frequency.hertz("43"),
        1);

    var unfiltered = currentCalculator.calculate(
        values, voltage, List.of(), cutoffSweep);

    var filtered = currentCalculator.calculate(
        values, voltage, List.of(BW4_HIGH_PASS), cutoffSweep);

    var currentBefore = unfiltered.response()
        .points().getFirst().current().amperes();

    var currentAfter = filtered.response()
        .points().getFirst().current().amperes();

    var expected = currentBefore.divide(Values.decimal("2").sqrt());

    assertValueCloseTo(expected, currentAfter, TOLERANCE);
  }

  private EffectiveVentedEnclosureValues<BigDecimal> createValues() {

    var source =
        TestDrivers.eighteenSound10NW650Supplied();

    var effectiveDriver =
        new EffectiveDriver(
            source.parameters(),
            source.limits(),
            source.characteristics());

    var resolver =
        new EffectiveVentedEnclosureValuesResolver<BigDecimal>(
            new ThieleSmallResolver(),
            EVALUATOR);

    return resolver.resolve(
            effectiveDriver,
            Volume.litres("30"),
            Frequency.hertz("60"),
            Area.squareCentimetres("114"),
            new SuppliedValue<>(QFactor.of("70")),
            new SuppliedValue<>(QFactor.of("7")),
            new SuppliedValue<>(QFactor.of("60")))
        .orElseThrow();
  }}
