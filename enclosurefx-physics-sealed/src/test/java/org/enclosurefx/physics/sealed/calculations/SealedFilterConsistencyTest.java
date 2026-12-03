package org.enclosurefx.physics.sealed.calculations;

import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.calculations.FilterChainTransferFunctionCalculator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.physics.formulas.AcousticConstants;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

/** Regression: sealed SPL and peak excursion must use the same filtered RMS excitation. */
class SealedFilterConsistencyTest {

  @Test
  void lowPassAtCutoffAttenuatesSplAndPeakExcursionByThreeDecibels() {
    var values = new EffectiveSealedEnclosureValuesResolver<BigDecimal>(
        new ThieleSmallResolver(), EVALUATOR)
        .resolve(TestDrivers.eighteenSound10NW650Supplied().parameters(),
            Volume.litres("30"), supplied(QFactor.of("70")), supplied(QFactor.of("20")))
        .orElseThrow();

    var sweepCalculator = new FrequencySweepCalculator<BigDecimal>(EVALUATOR);
    var excitationCalculator = new DriverExcitationCalculator<>(
        new FilterChainTransferFunctionCalculator<>(EVALUATOR), EVALUATOR);
    var smallSignalCalculator = new SealedDriverSmallSignalCalculator<BigDecimal>(EVALUATOR);
    var excursionCalculator = new SealedExcursionCalculator<>(
        smallSignalCalculator, sweepCalculator, excitationCalculator);
    var splCalculator = new SealedSplCalculator<>(
        smallSignalCalculator, sweepCalculator, excitationCalculator, EVALUATOR);

    var cutoff = Frequency.hertz("100");
    var sweep = new FrequencySweep(cutoff, cutoff, 1);
    var voltage = Voltage.volts("2.83");
    var filter = new ButterworthFilter(FilterPass.LOW, FilterOrder.of(1), cutoff);

    var unfilteredExcursion = excursionCalculator.calculate(values, voltage, List.of(), sweep)
        .response().points().getFirst().excursion().metres();
    var filteredExcursion = excursionCalculator.calculate(values, voltage, List.of(filter), sweep)
        .response().points().getFirst().excursion().metres();
    assertEquals(1.0 / Math.sqrt(2.0),
        EVALUATOR.toDouble(filteredExcursion) / EVALUATOR.toDouble(unfilteredExcursion), 1.0e-9);

    var unfilteredSpl = splCalculator.calculate(values, voltage, List.of(), sweep)
        .response().points().getFirst().spl().decibels();
    var filteredSpl = splCalculator.calculate(values, voltage, List.of(filter), sweep)
        .response().points().getFirst().spl().decibels();
    assertEquals(-10.0 * Math.log10(2.0),
        EVALUATOR.toDouble(filteredSpl) - EVALUATOR.toDouble(unfilteredSpl), 1.0e-8);
  }
  @Test
  void sealedSplAndFrequencyResponseUseTheSamePhysicalTransfer() {
    var values = new EffectiveSealedEnclosureValuesResolver<BigDecimal>(
        new ThieleSmallResolver(), EVALUATOR)
        .resolve(TestDrivers.eighteenSound10NW650Supplied().parameters(),
            Volume.litres("30"), supplied(QFactor.of("70")), supplied(QFactor.of("20")))
        .orElseThrow();

    var sweepCalculator = new FrequencySweepCalculator<BigDecimal>(EVALUATOR);
    var transfer = new SealedTransferFunctionCalculator<>(sweepCalculator, EVALUATOR);
    var responseCalculator = new SealedFrequencyResponseCalculator<>(transfer, EVALUATOR);
    var excitationCalculator = new DriverExcitationCalculator<>(
        new FilterChainTransferFunctionCalculator<>(EVALUATOR), EVALUATOR);
    var splCalculator = new SealedSplCalculator<>(
        new SealedDriverSmallSignalCalculator<>(EVALUATOR),
        sweepCalculator, excitationCalculator, EVALUATOR);

    var frequency = Frequency.hertz("100");
    var sweep = new FrequencySweep(frequency, frequency, 1);
    List<Filter> filters = List.of(new ButterworthFilter(
        FilterPass.LOW, FilterOrder.of(1), frequency));

    var responseDb = responseCalculator.calculate(values, filters, sweep)
        .response().points().getFirst().magnitude().decibels();
    var splDb = splCalculator.calculate(values, Voltage.volts("1"), filters, sweep)
        .response().points().getFirst().spl().decibels();

    // p(1m) = rho * omega * Sd * |v| / (2*pi)
    // H = omega * Mms * Re * v / Bl at the 1 V reference.
    // Thus p / |H| = rho * Sd * Bl / (2*pi * Mms * Re).
    var driver = values.driver();
    double rho = EVALUATOR.toDouble(AcousticConstants.AIR_DENSITY.kilogramsPerCubicMetre());
    double pref = EVALUATOR.toDouble(AcousticConstants.REFERENCE_SOUND_PRESSURE.pascals());
    double pressurePerTransfer = rho
        * EVALUATOR.toDouble(driver.sd())
        * EVALUATOR.toDouble(driver.bl())
        / (2.0 * Math.PI
            * EVALUATOR.toDouble(driver.mms())
            * EVALUATOR.toDouble(driver.re()));
    double expectedSpl = EVALUATOR.toDouble(responseDb)
        + 20.0 * Math.log10(pressurePerTransfer / pref);

    assertEquals(expectedSpl, EVALUATOR.toDouble(splDb), 1.0e-8);
  }

}
