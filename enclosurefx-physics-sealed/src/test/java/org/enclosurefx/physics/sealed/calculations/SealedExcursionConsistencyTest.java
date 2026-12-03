package org.enclosurefx.physics.sealed.calculations;

import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.enclosurefx.test.math.TestMath.assertValueCloseTo;

import java.math.BigDecimal;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Values;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.calculations.FilterChainTransferFunctionCalculator;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

/**
 * Regression for the RMS-input / peak-excursion convention shared with vented.
 *
 * The small-signal state uses RMS voltage and returns RMS displacement.
 * The reported excursion graph must instead use peak displacement for Xmax.
 */
class SealedExcursionConsistencyTest {

  @Test
  void excursionGraphReportsPeakRatherThanRmsDisplacement() {
    var values = new EffectiveSealedEnclosureValuesResolver<BigDecimal>(
        new ThieleSmallResolver(), EVALUATOR)
        .resolve(TestDrivers.eighteenSound10NW650Supplied().parameters(),
            Volume.litres("30"),
            supplied(QFactor.of("70")),
            supplied(QFactor.of("20")))
        .orElseThrow();

    var smallSignal = new SealedDriverSmallSignalCalculator<>(EVALUATOR);
    var calculator = new SealedExcursionCalculator<>(
        smallSignal, new FrequencySweepCalculator<>(EVALUATOR),
        new DriverExcitationCalculator<>(new FilterChainTransferFunctionCalculator<>(EVALUATOR), EVALUATOR));
    var frequency = Frequency.hertz("100");
    var voltage = Voltage.volts("2.83");
    var sweep = new FrequencySweep(frequency, frequency, 1);

    var rmsExcursion = smallSignal.calculate(values, frequency, voltage)
        .value().excursion().metres();
    var expectedPeak = rmsExcursion.multiply(Values.decimal("2").sqrt());

    var actual = calculator.calculate(values, voltage, sweep)
        .response().points().getFirst().excursion().metres();

    assertValueCloseTo(expectedPeak, actual, "1E-15");
  }
}
