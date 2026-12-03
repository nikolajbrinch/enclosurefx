package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.enclosurefx.test.math.TestMath.assertValueCloseTo;

import java.math.BigDecimal;

import java.util.List;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.calculations.FilterChainTransferFunctionCalculator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

class VentedPortVelocityCalculatorTest {

  private static final String TOLERANCE = "1E-15";

  private final VentedDriverSmallSignalCalculator<BigDecimal>
      smallSignalCalculator =
      new VentedDriverSmallSignalCalculator<>(EVALUATOR);
  private final DriverExcitationCalculator<BigDecimal> driverExcitationCalculator =
      new DriverExcitationCalculator<>(
          new FilterChainTransferFunctionCalculator<>(EVALUATOR),
          EVALUATOR);
  private final FrequencySweepCalculator<BigDecimal> sweepCalculator =
      new FrequencySweepCalculator<>(EVALUATOR);

  private final VentedPortVelocityCalculator<BigDecimal> calculator =
      new VentedPortVelocityCalculator<>(
          smallSignalCalculator,
          driverExcitationCalculator,
          sweepCalculator,
          EVALUATOR);

  private final EffectiveVentedEnclosureValues<BigDecimal> values =
      createValues();

  @Test
  void portVelocityIsPeakMagnitudeOfComplexSmallSignalVelocity() {

    var frequency =
        Frequency.hertz("100");

    var voltage =
        Voltage.volts("2.83");

    var sweep =
        new FrequencySweep(
            frequency,
            frequency,
            1);

    var result =
        calculator.calculate(
            values,
            voltage,
            List.of(),
            sweep);

    var state =
        smallSignalCalculator.calculate(
                values,
                frequency,
                voltage)
            .value();

    var velocity =
        state.portVelocity();

    var rmsMagnitude =
        EVALUATOR.hypot(
            EVALUATOR.apply(
                velocity.real()
                    .metresPerSecond()),
            EVALUATOR.apply(
                velocity.imaginary()
                    .metresPerSecond()));

    var peakMagnitude =
        EVALUATOR.multiply(
            EVALUATOR.sqrt(
                EVALUATOR.two()),
            rmsMagnitude);

    assertValueCloseTo(
        EVALUATOR.toValue(peakMagnitude),
        result.response().points()
            .getFirst()
            .velocity()
            .metresPerSecond(),
        TOLERANCE);
  }

  @Test
  void portVelocityScalesLinearlyWithInputVoltage() {

    var sweep =
        new FrequencySweep(
            Frequency.hertz("100"),
            Frequency.hertz("100"),
            1);

    var oneVolt =
        calculator.calculate(
            values,
            Voltage.volts("1"),
            List.of(),
            sweep);

    var twoVolts =
        calculator.calculate(
            values,
            Voltage.volts("2"),
            List.of(),
            sweep);

    var oneVoltVelocity =
        EVALUATOR.apply(
            oneVolt.response().points()
                .getFirst()
                .velocity()
                .metresPerSecond());

    var expected =
        EVALUATOR.multiply(
            EVALUATOR.two(),
            oneVoltVelocity);

    assertValueCloseTo(
        EVALUATOR.toValue(expected),
        twoVolts.response().points()
            .getFirst()
            .velocity()
            .metresPerSecond(),
        TOLERANCE);
  }

  @Test
  void portVelocityIsNeverNegative() {

    var sweep =
        new FrequencySweep(
            Frequency.hertz("20"),
            Frequency.hertz("200"),
            12);

    var result =
        calculator.calculate(
            values,
            Voltage.volts("2.83"),
            List.of(),
            sweep);

    for (var point : result.response().points()) {
      org.junit.jupiter.api.Assertions.assertTrue(
          EVALUATOR.apply(
                  point.velocity()
                      .metresPerSecond())
              .signum() >= 0,
          () ->
              "Expected non-negative port velocity at "
                  + point.frequency()
                  + ", but was "
                  + point.velocity());
    }
  }

  @Test
  void responseContainsSameFrequenciesAsSweepCalculator() {

    var sweep =
        new FrequencySweep(
            Frequency.hertz("20"),
            Frequency.hertz("200"),
            12);

    var expectedFrequencies =
        sweepCalculator.calculate(sweep);

    var result =
        calculator.calculate(
            values,
            Voltage.volts("2.83"),
            List.of(),
            sweep);

    org.junit.jupiter.api.Assertions.assertEquals(
        expectedFrequencies.size(),
        result.response().points().size());

    for (var i = 0; i < expectedFrequencies.size(); i++) {
      org.junit.jupiter.api.Assertions.assertEquals(
          expectedFrequencies.get(i),
          result.response().points()
              .get(i)
              .frequency());
    }
  }

  @Test
  void everyResponsePointIsPeakMagnitudeOfSmallSignalPortVelocity() {

    var sweep =
        new FrequencySweep(
            Frequency.hertz("20"),
            Frequency.hertz("200"),
            12);

    var voltage =
        Voltage.volts("2.83");

    var frequencies =
        sweepCalculator.calculate(sweep);

    var result =
        calculator.calculate(
            values,
            voltage,
            List.of(),
            sweep);

    var sqrtTwo =
        EVALUATOR.sqrt(
            EVALUATOR.two());

    for (var i = 0; i < frequencies.size(); i++) {

      var frequency =
          frequencies.get(i);

      var state =
          smallSignalCalculator.calculate(
                  values,
                  frequency,
                  voltage)
              .value();

      var velocity =
          state.portVelocity();

      var rmsMagnitude =
          EVALUATOR.hypot(
              EVALUATOR.apply(
                  velocity.real()
                      .metresPerSecond()),
              EVALUATOR.apply(
                  velocity.imaginary()
                      .metresPerSecond()));

      var expected =
          EVALUATOR.multiply(
              sqrtTwo,
              rmsMagnitude);

      assertValueCloseTo(
          EVALUATOR.toValue(expected),
          result.response().points()
              .get(i)
              .velocity()
              .metresPerSecond(),
          TOLERANCE);
    }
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
  }
}
