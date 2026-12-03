package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.enclosurefx.test.math.TestMath.assertValueCloseTo;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import java.util.List;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.formulas.AcousticConstants;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.FilterChainTransferFunctionCalculator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

class VentedSplCalculatorTest {

  private static final String TOLERANCE = "1E-15";

  private final FrequencySweepCalculator<BigDecimal> sweepCalculator = new FrequencySweepCalculator<>(EVALUATOR);

  private final VentedFrequencyResponseCalculator<BigDecimal> responseCalculator = new VentedFrequencyResponseCalculator<>(
      new VentedSystemTransferFunctionCalculator<>(
          new VentedPhysicalTransferFunctionCalculator<>(
              new VentedDriverSmallSignalCalculator<>(EVALUATOR), sweepCalculator, EVALUATOR),
          new FilterChainTransferFunctionCalculator<>(EVALUATOR), EVALUATOR), EVALUATOR);

  private final VentedDriverSmallSignalCalculator<BigDecimal> smallSignalCalculator =
      new VentedDriverSmallSignalCalculator<>(EVALUATOR);
  private final VentedAcousticPressureCalculator<BigDecimal> pressureCalculator =
      new VentedAcousticPressureCalculator<>(smallSignalCalculator, EVALUATOR);
  private final DriverExcitationCalculator<BigDecimal> excitationCalculator =
      new DriverExcitationCalculator<>(new FilterChainTransferFunctionCalculator<>(EVALUATOR), EVALUATOR);
  private final VentedSplCalculator<BigDecimal> calculator = new VentedSplCalculator<>(
      pressureCalculator, responseCalculator, sweepCalculator, excitationCalculator, EVALUATOR);

  private final EffectiveVentedEnclosureValues<BigDecimal> values = createValues();

  @Test
  void responseContainsSameFrequenciesAsSweepCalculator() {
    var sweep = new FrequencySweep(Frequency.hertz("20"), Frequency.hertz("200"), 12);
    var expectedFrequencies = sweepCalculator.calculate(sweep);
    var result = calculator.calculate(values, Voltage.volts("2.83"), List.of(), sweep);

    assertEquals(expectedFrequencies.size(), result.response().points().size());

    for (var i = 0; i < expectedFrequencies.size(); i++) {
      assertEquals(expectedFrequencies.get(i), result.response().points().get(i).frequency());
    }
  }

  @Test
  void splIsDerivedFromThePhysicalPressureAcrossTheSweep() {
    var sweep = new FrequencySweep(Frequency.hertz("20"), Frequency.hertz("200"), 12);
    var voltage = Voltage.volts("2.83");
    var splResponse = calculator.calculate(values, voltage, List.of(), sweep);

    for (var point : splResponse.response().points()) {
      var pressure = pressureCalculator.calculate(values, point.frequency(), voltage).value();
      var real = EVALUATOR.apply(pressure.real().pascals());
      var imaginary = EVALUATOR.apply(pressure.imaginary().pascals());
      var magnitude = EVALUATOR.hypot(real, imaginary);
      var expectedSpl = EVALUATOR.multiply(EVALUATOR.fromInt(20),
          EVALUATOR.log10(EVALUATOR.divide(magnitude,
              EVALUATOR.apply(AcousticConstants.REFERENCE_SOUND_PRESSURE.pascals()))));
      assertValueCloseTo(EVALUATOR.toValue(expectedSpl), point.spl().decibels(), TOLERANCE);
    }
  }

  @Test
  void filtersAttenuatePhysicalSplByThreeDecibelsAtCutoff() {
    var frequency = Frequency.hertz("100");
    var sweep = new FrequencySweep(frequency, frequency, 1);
    List<Filter> filters = List.of(
        new ButterworthFilter(FilterPass.LOW, FilterOrder.of(1), frequency));

    var unfiltered = calculator.calculate(values, Voltage.volts("2.83"), List.of(), sweep)
        .response().points().getFirst().spl().decibels();
    var filtered = calculator.calculate(values, Voltage.volts("2.83"), filters, sweep)
        .response().points().getFirst().spl().decibels();

    assertEquals(-10.0 * Math.log10(2.0),
        EVALUATOR.toDouble(filtered) - EVALUATOR.toDouble(unfiltered), 1.0e-8);
  }

  @Test
  void doublingVoltageIncreasesSplBySixPointZeroTwoDecibels() {

    var sweep = new FrequencySweep(Frequency.hertz("100"), Frequency.hertz("100"), 1);

    var reference = calculator.calculate(values, Voltage.volts("2.83"), List.of(), sweep).response().points().getFirst().spl();

    var doubled = calculator.calculate(values, Voltage.volts("5.66"), List.of(), sweep).response().points().getFirst().spl();

    var actualIncrease = EVALUATOR.subtract(EVALUATOR.apply(doubled.decibels()), EVALUATOR.apply(reference.decibels()));

    var expectedIncrease = EVALUATOR.multiply(EVALUATOR.fromInt(20), EVALUATOR.log10(EVALUATOR.fromInt(2)));

    assertValueCloseTo(EVALUATOR.toValue(expectedIncrease), EVALUATOR.toValue(actualIncrease), TOLERANCE);
  }

  @Test
  void responsePointValueIsSpl() {
    var sweep = new FrequencySweep(Frequency.hertz("100"), Frequency.hertz("100"), 1);
    var result = calculator.calculate(values, Voltage.volts("2.83"), List.of(), sweep);
    var point = result.response().points().getFirst();

    assertEquals(point.spl(), point.value());
  }

  private EffectiveVentedEnclosureValues<BigDecimal> createValues() {
    var source = TestDrivers.eighteenSound10NW650Supplied();
    var effectiveDriver = new EffectiveDriver(source.parameters(), source.limits(), source.characteristics());
    var resolver = new EffectiveVentedEnclosureValuesResolver<BigDecimal>(new ThieleSmallResolver(), EVALUATOR);

    return resolver.resolve(effectiveDriver, Volume.litres("30"), Frequency.hertz("60"), Area.squareCentimetres("114"),
        new SuppliedValue<>(QFactor.of("70")), new SuppliedValue<>(QFactor.of("7")), new SuppliedValue<>(QFactor.of("60"))).orElseThrow();
  }
}
