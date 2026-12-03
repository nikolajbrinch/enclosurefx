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
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.physics.formulas.AcousticConstants;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

class VentedAcousticPressureCalculatorTest {

  private static final String TOLERANCE = "1E-15";

  private final VentedDriverSmallSignalCalculator<BigDecimal>
      smallSignalCalculator =
      new VentedDriverSmallSignalCalculator<>(EVALUATOR);

  private final VentedAcousticPressureCalculator<BigDecimal> calculator =
      new VentedAcousticPressureCalculator<>(
          smallSignalCalculator,
          EVALUATOR);

  private final EffectiveVentedEnclosureValues<BigDecimal> values =
      createValues();

  @Test
  void pressureIsCalculatedFromNetAcousticVolumeVelocity() {

    var frequency = Frequency.hertz("100");
    var voltage = Voltage.volts("2.83");

    var state =
        smallSignalCalculator.calculate(
                values,
                frequency,
                voltage)
            .value();

    var driverVolumeVelocity =
        state.driverVolumeVelocity();

    var portVolumeVelocity =
        state.portVolumeVelocity();
    var leakageVolumeVelocity = state.leakageVolumeVelocity();

    /*
     * Current acoustic reference convention:
     *
     *   U = Ud - Up - Uleak
     */
    var volumeVelocityReal =
        EVALUATOR.subtract(
            EVALUATOR.subtract(
                EVALUATOR.apply(driverVolumeVelocity.real().cubicMetresPerSecond()),
                EVALUATOR.apply(portVolumeVelocity.real().cubicMetresPerSecond())),
            EVALUATOR.apply(leakageVolumeVelocity.real().cubicMetresPerSecond()));

    var volumeVelocityImaginary =
        EVALUATOR.subtract(
            EVALUATOR.subtract(
                EVALUATOR.apply(driverVolumeVelocity.imaginary().cubicMetresPerSecond()),
                EVALUATOR.apply(portVolumeVelocity.imaginary().cubicMetresPerSecond())),
            EVALUATOR.apply(leakageVolumeVelocity.imaginary().cubicMetresPerSecond()));

    /*
     * k = omega * rho / (2*pi*r)
     *
     * with r = 1 m.
     */
    var twoPi =
        EVALUATOR.apply(
            FormulaConstants.TWO_PI);

    var omega =
        EVALUATOR.multiply(
            twoPi,
            EVALUATOR.apply(
                frequency.hertz()));

    var airDensity =
        EVALUATOR.apply(
            AcousticConstants.AIR_DENSITY
                .kilogramsPerCubicMetre());

    var pressureFactor =
        EVALUATOR.divide(
            EVALUATOR.multiply(
                omega,
                airDensity),
            twoPi);

    /*
     * p = j * k * U
     *
     * U = Ur + jUi
     *
     * p = -kUi + j*kUr
     */
    var expectedReal =
        EVALUATOR.negate(
            EVALUATOR.multiply(
                pressureFactor,
                volumeVelocityImaginary));

    var expectedImaginary =
        EVALUATOR.multiply(
            pressureFactor,
            volumeVelocityReal);

    var result =
        calculator.calculate(
            values,
            frequency,
            voltage);

    assertValueCloseTo(
        EVALUATOR.toValue(expectedReal),
        result.value()
            .real()
            .pascals(),
        TOLERANCE);

    assertValueCloseTo(
        EVALUATOR.toValue(expectedImaginary),
        result.value()
            .imaginary()
            .pascals(),
        TOLERANCE);
  }

  @Test
  void pressureScalesLinearlyWithInputVoltage() {

    var frequency =
        Frequency.hertz("100");

    var oneVolt =
        calculator.calculate(
            values,
            frequency,
            Voltage.volts("1"));

    var twoVolts =
        calculator.calculate(
            values,
            frequency,
            Voltage.volts("2"));

    var expectedReal =
        oneVolt.value()
            .real()
            .pascals()
            .multiply(
                org.enclosurefx.math.Values.decimal("2"));

    var expectedImaginary =
        oneVolt.value()
            .imaginary()
            .pascals()
            .multiply(
                org.enclosurefx.math.Values.decimal("2"));

    assertValueCloseTo(
        expectedReal,
        twoVolts.value()
            .real()
            .pascals(),
        TOLERANCE);

    assertValueCloseTo(
        expectedImaginary,
        twoVolts.value()
            .imaginary()
            .pascals(),
        TOLERANCE);
  }

  @Test
  void pressureFrequencyIsInputFrequency() {

    var frequency =
        Frequency.hertz("100");

    var result =
        calculator.calculate(
            values,
            frequency,
            Voltage.volts("2.83"));

    org.junit.jupiter.api.Assertions.assertEquals(
        frequency,
        result.frequency());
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
