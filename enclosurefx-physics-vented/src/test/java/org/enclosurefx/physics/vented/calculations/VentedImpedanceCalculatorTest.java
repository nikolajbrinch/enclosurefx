package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.enclosurefx.test.math.TestMath.assertValueCloseTo;

import java.math.BigDecimal;

import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

class VentedImpedanceCalculatorTest {

  private static final String TOLERANCE = "1E-15";

  private final ValueEvaluator<BigDecimal> evaluator =
      EVALUATOR;

  private final VentedDriverSmallSignalCalculator<BigDecimal>
      smallSignalCalculator =
      new VentedDriverSmallSignalCalculator<>(EVALUATOR);

  private final FrequencySweepCalculator<BigDecimal> sweepCalculator =
      new FrequencySweepCalculator<>(EVALUATOR);

  private final VentedImpedanceCalculator<BigDecimal> calculator =
      new VentedImpedanceCalculator<>(
          smallSignalCalculator,
          sweepCalculator,
          EVALUATOR);

  private final EffectiveVentedEnclosureValues<BigDecimal> values =
      createValues();

  @Test
  void impedanceMagnitudeIsMagnitudeOfComplexSmallSignalImpedance() {

    var sweep =
        new FrequencySweep(
            Frequency.hertz("100"),
            Frequency.hertz("100"),
            1);

    var result =
        calculator.calculate(
            values,
            Voltage.volts("2.83"),
            sweep);

    var point = result.response().points().getFirst();

    var state =
        smallSignalCalculator.calculate(
                values,
                Frequency.hertz("100"),
                Voltage.volts("2.83"))
            .value();

    var impedance =
        state.impedance();

    var expected =
        evaluator.hypot(
            evaluator.apply(
                impedance.real().ohms()),
            evaluator.apply(
                impedance.imaginary().ohms()));

    assertValueCloseTo(
        evaluator.toValue(expected),
        point.impedance().ohms(),
        TOLERANCE);
  }

  @Test
  void impedanceMagnitudeIsIndependentOfInputVoltage() {

    var sweep =
        new FrequencySweep(
            Frequency.hertz("100"),
            Frequency.hertz("100"),
            1);

    var oneVolt =
        calculator.calculate(
            values,
            Voltage.volts("1"),
            sweep);

    var tenVolts =
        calculator.calculate(
            values,
            Voltage.volts("10"),
            sweep);

    assertValueCloseTo(
        oneVolt.response().points()
            .getFirst()
            .impedance()
            .ohms(),
        tenVolts.response().points()
            .getFirst()
            .impedance()
            .ohms(),
        TOLERANCE);
  }

  @Test
  void impedanceMagnitudeIsNeverNegative() {

    var sweep =
        new FrequencySweep(
            Frequency.hertz("20"),
            Frequency.hertz("200"),
            12);

    var result =
        calculator.calculate(
            values,
            Voltage.volts("2.83"),
            sweep);

    for (var point : result.response().points()) {
      org.junit.jupiter.api.Assertions.assertTrue(
          evaluator.apply(
                  point.impedance().ohms())
              .signum() >= 0,
          () ->
              "Expected non-negative impedance at "
                  + point.frequency()
                  + ", but was "
                  + point.impedance());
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
  void everyResponsePointMatchesSmallSignalImpedanceMagnitude() {

    var sweep =
        new FrequencySweep(
            Frequency.hertz("20"),
            Frequency.hertz("200"),
            12);

    var frequencies =
        sweepCalculator.calculate(sweep);

    var result =
        calculator.calculate(
            values,
            Voltage.volts("2.83"),
            sweep);

    for (var i = 0; i < frequencies.size(); i++) {

      var frequency =
          frequencies.get(i);

      var state =
          smallSignalCalculator.calculate(
                  values,
                  frequency,
                  Voltage.volts("2.83"))
              .value();

      var impedance =
          state.impedance();

      var expected =
          evaluator.hypot(
              evaluator.apply(
                  impedance.real().ohms()),
              evaluator.apply(
                  impedance.imaginary().ohms()));

      assertValueCloseTo(
          evaluator.toValue(expected),
          result.response().points()
              .get(i)
              .impedance()
              .ohms(),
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
