package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.enclosurefx.test.math.TestMath.assertValueCloseTo;

import java.math.BigDecimal;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.ComplexQuantity;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

class VentedDriverSmallSignalCalculatorTest {

  private static final String TOLERANCE = "1E-15";

  private final ValueEvaluator<BigDecimal> evaluator = EVALUATOR;

  private final VentedDriverSmallSignalCalculator<BigDecimal> calculator = new VentedDriverSmallSignalCalculator<>(EVALUATOR);

  private final EffectiveVentedEnclosureValues<BigDecimal> values = createValues();

  @Test
  void driverVolumeVelocityIsConeAreaTimesDriverVelocity() {

    var state = calculate("100", "2.83");

    var sd = values.driver().parameters().sd();

    var expectedReal = evaluator.multiply(sd, evaluator.apply(state.driverVelocity().real().metresPerSecond()));

    var expectedImaginary = evaluator.multiply(sd, evaluator.apply(state.driverVelocity().imaginary().metresPerSecond()));

    assertValueCloseTo(evaluator.toValue(expectedReal), state.driverVolumeVelocity().real().cubicMetresPerSecond(), TOLERANCE);

    assertValueCloseTo(evaluator.toValue(expectedImaginary), state.driverVolumeVelocity().imaginary().cubicMetresPerSecond(), TOLERANCE);
  }

  @Test
  void portVolumeVelocityIsPortAreaTimesPortVelocity() {

    var state = calculate("100", "2.83");

    var portArea = values.portArea();

    var expectedReal = evaluator.multiply(portArea, evaluator.apply(state.portVelocity().real().metresPerSecond()));

    var expectedImaginary = evaluator.multiply(portArea, evaluator.apply(state.portVelocity().imaginary().metresPerSecond()));

    assertValueCloseTo(evaluator.toValue(expectedReal), state.portVolumeVelocity().real().cubicMetresPerSecond(), TOLERANCE);

    assertValueCloseTo(evaluator.toValue(expectedImaginary), state.portVolumeVelocity().imaginary().cubicMetresPerSecond(), TOLERANCE);
  }

  @Test
  void impedanceIsIndependentOfInputVoltage() {

    var oneVolt = calculate("100", "1");
    var tenVolts = calculate("100", "10");

    assertValueCloseTo(oneVolt.impedance().real().ohms(), tenVolts.impedance().real().ohms(), TOLERANCE);

    assertValueCloseTo(oneVolt.impedance().imaginary().ohms(), tenVolts.impedance().imaginary().ohms(), TOLERANCE);
  }

  @Test
  void currentScalesLinearlyWithInputVoltage() {

    var oneVolt = calculate("100", "1");
    var twoVolts = calculate("100", "2");

    assertTwice(oneVolt.current().real().amperes(), twoVolts.current().real().amperes());

    assertTwice(oneVolt.current().imaginary().amperes(), twoVolts.current().imaginary().amperes());
  }

  @Test
  void driverVelocityScalesLinearlyWithInputVoltage() {

    var oneVolt = calculate("100", "1");
    var twoVolts = calculate("100", "2");

    assertTwice(oneVolt.driverVelocity().real().metresPerSecond(), twoVolts.driverVelocity().real().metresPerSecond());

    assertTwice(oneVolt.driverVelocity().imaginary().metresPerSecond(), twoVolts.driverVelocity().imaginary().metresPerSecond());
  }

  @Test
  void driverVolumeVelocityScalesLinearlyWithInputVoltage() {

    var oneVolt = calculate("100", "1");
    var twoVolts = calculate("100", "2");

    assertTwice(oneVolt.driverVolumeVelocity().real().cubicMetresPerSecond(),
        twoVolts.driverVolumeVelocity().real().cubicMetresPerSecond());

    assertTwice(oneVolt.driverVolumeVelocity().imaginary().cubicMetresPerSecond(),
        twoVolts.driverVolumeVelocity().imaginary().cubicMetresPerSecond());
  }

  @Test
  void portVelocityScalesLinearlyWithInputVoltage() {

    var oneVolt = calculate("100", "1");
    var twoVolts = calculate("100", "2");

    assertTwice(oneVolt.portVelocity().real().metresPerSecond(), twoVolts.portVelocity().real().metresPerSecond());

    assertTwice(oneVolt.portVelocity().imaginary().metresPerSecond(), twoVolts.portVelocity().imaginary().metresPerSecond());
  }

  @Test
  void portVolumeVelocityScalesLinearlyWithInputVoltage() {

    var oneVolt = calculate("100", "1");
    var twoVolts = calculate("100", "2");

    assertTwice(oneVolt.portVolumeVelocity().real().cubicMetresPerSecond(), twoVolts.portVolumeVelocity().real().cubicMetresPerSecond());

    assertTwice(oneVolt.portVolumeVelocity().imaginary().cubicMetresPerSecond(),
        twoVolts.portVolumeVelocity().imaginary().cubicMetresPerSecond());
  }

  @Test
  void excursionScalesLinearlyWithInputVoltage() {

    var oneVolt = calculate("100", "1");
    var twoVolts = calculate("100", "2");

    assertTwice(oneVolt.excursion().metres(), twoVolts.excursion().metres());
  }

  @Test
  void excursionEqualsDriverVelocityMagnitudeDividedByOmega() {

    var frequency = Frequency.hertz("100");

    var state = calculator.calculate(values, frequency, Voltage.volts("2.83")).value();

    var velocityMagnitude = evaluator.hypot(evaluator.apply(state.driverVelocity().real().metresPerSecond()),
        evaluator.apply(state.driverVelocity().imaginary().metresPerSecond()));

    var omega = evaluator.multiply(evaluator.apply(FormulaConstants.TWO_PI), evaluator.apply(frequency.hertz()));

    var expectedExcursion = evaluator.divide(velocityMagnitude, omega);

    assertValueCloseTo(evaluator.toValue(expectedExcursion), state.excursion().metres(), TOLERANCE);
  }

  @Test
  void realVoltageIsEquivalentToComplexVoltageWithZeroImaginaryPart() {

    var frequency = Frequency.hertz("100");
    var voltage = Voltage.volts("2.83");

    var realVoltageState = calculator.calculate(values, frequency, voltage).value();

    var complexVoltageState = calculator.calculate(values, frequency, new ComplexQuantity<>(voltage, Voltage.volts("0"))).value();

    assertValueCloseTo(realVoltageState.impedance().real().ohms(), complexVoltageState.impedance().real().ohms(), TOLERANCE);

    assertValueCloseTo(realVoltageState.impedance().imaginary().ohms(), complexVoltageState.impedance().imaginary().ohms(), TOLERANCE);

    assertValueCloseTo(realVoltageState.current().real().amperes(), complexVoltageState.current().real().amperes(), TOLERANCE);

    assertValueCloseTo(realVoltageState.current().imaginary().amperes(), complexVoltageState.current().imaginary().amperes(), TOLERANCE);

    assertValueCloseTo(realVoltageState.driverVelocity().real().metresPerSecond(),
        complexVoltageState.driverVelocity().real().metresPerSecond(), TOLERANCE);

    assertValueCloseTo(realVoltageState.driverVelocity().imaginary().metresPerSecond(),
        complexVoltageState.driverVelocity().imaginary().metresPerSecond(), TOLERANCE);

    assertValueCloseTo(realVoltageState.driverVolumeVelocity().real().cubicMetresPerSecond(),
        complexVoltageState.driverVolumeVelocity().real().cubicMetresPerSecond(), TOLERANCE);

    assertValueCloseTo(realVoltageState.driverVolumeVelocity().imaginary().cubicMetresPerSecond(),
        complexVoltageState.driverVolumeVelocity().imaginary().cubicMetresPerSecond(), TOLERANCE);

    assertValueCloseTo(realVoltageState.portVelocity().real().metresPerSecond(),
        complexVoltageState.portVelocity().real().metresPerSecond(), TOLERANCE);

    assertValueCloseTo(realVoltageState.portVelocity().imaginary().metresPerSecond(),
        complexVoltageState.portVelocity().imaginary().metresPerSecond(), TOLERANCE);

    assertValueCloseTo(realVoltageState.portVolumeVelocity().real().cubicMetresPerSecond(),
        complexVoltageState.portVolumeVelocity().real().cubicMetresPerSecond(), TOLERANCE);

    assertValueCloseTo(realVoltageState.portVolumeVelocity().imaginary().cubicMetresPerSecond(),
        complexVoltageState.portVolumeVelocity().imaginary().cubicMetresPerSecond(), TOLERANCE);

    assertValueCloseTo(realVoltageState.excursion().metres(), complexVoltageState.excursion().metres(), TOLERANCE);
  }

  @Test
  void imaginaryVoltageRotatesSmallSignalStateByNinetyDegrees() {

    var frequency = Frequency.hertz("100");
    var voltage = Voltage.volts("2.83");

    var realVoltageState = calculator.calculate(values, frequency, voltage).value();

    var imaginaryVoltageState = calculator.calculate(values, frequency, new ComplexQuantity<>(Voltage.volts("0"), voltage)).value();

    /*
     * Impedance is independent of excitation.
     */
    assertValueCloseTo(realVoltageState.impedance().real().ohms(), imaginaryVoltageState.impedance().real().ohms(), TOLERANCE);

    assertValueCloseTo(realVoltageState.impedance().imaginary().ohms(), imaginaryVoltageState.impedance().imaginary().ohms(), TOLERANCE);

    /*
     * Multiplication by j rotates a complex value +90 degrees:
     *
     * j * (a + jb) = -b + ja
     */
    assertRotatedByNinetyDegrees(realVoltageState.current().real().amperes(), realVoltageState.current().imaginary().amperes(),
        imaginaryVoltageState.current().real().amperes(), imaginaryVoltageState.current().imaginary().amperes());

    assertRotatedByNinetyDegrees(realVoltageState.driverVelocity().real().metresPerSecond(),
        realVoltageState.driverVelocity().imaginary().metresPerSecond(), imaginaryVoltageState.driverVelocity().real().metresPerSecond(),
        imaginaryVoltageState.driverVelocity().imaginary().metresPerSecond());

    assertRotatedByNinetyDegrees(realVoltageState.driverVolumeVelocity().real().cubicMetresPerSecond(),
        realVoltageState.driverVolumeVelocity().imaginary().cubicMetresPerSecond(),
        imaginaryVoltageState.driverVolumeVelocity().real().cubicMetresPerSecond(),
        imaginaryVoltageState.driverVolumeVelocity().imaginary().cubicMetresPerSecond());

    assertRotatedByNinetyDegrees(realVoltageState.portVelocity().real().metresPerSecond(),
        realVoltageState.portVelocity().imaginary().metresPerSecond(), imaginaryVoltageState.portVelocity().real().metresPerSecond(),
        imaginaryVoltageState.portVelocity().imaginary().metresPerSecond());

    assertRotatedByNinetyDegrees(realVoltageState.portVolumeVelocity().real().cubicMetresPerSecond(),
        realVoltageState.portVolumeVelocity().imaginary().cubicMetresPerSecond(),
        imaginaryVoltageState.portVolumeVelocity().real().cubicMetresPerSecond(),
        imaginaryVoltageState.portVolumeVelocity().imaginary().cubicMetresPerSecond());

    /*
     * Excursion is a magnitude, so phase rotation must not change it.
     */
    assertValueCloseTo(realVoltageState.excursion().metres(), imaginaryVoltageState.excursion().metres(), TOLERANCE);
  }

  private void assertRotatedByNinetyDegrees(Value originalReal, Value originalImaginary, Value rotatedReal, Value rotatedImaginary) {

    var expectedReal = evaluator.negate(evaluator.apply(originalImaginary));

    var expectedImaginary = evaluator.apply(originalReal);

    assertValueCloseTo(evaluator.toValue(expectedReal), rotatedReal, TOLERANCE);

    assertValueCloseTo(evaluator.toValue(expectedImaginary), rotatedImaginary, TOLERANCE);
  }

  private org.enclosurefx.physics.vented.VentedSmallSignalState calculate(String frequency, String voltage) {

    return calculator.calculate(values, Frequency.hertz(frequency), Voltage.volts(voltage)).value();
  }

  private void assertTwice(Value original, Value doubled) {

    var expected = evaluator.multiply(evaluator.fromInt(2), evaluator.apply(original));

    assertValueCloseTo(evaluator.toValue(expected), doubled, TOLERANCE);
  }

  private EffectiveVentedEnclosureValues<BigDecimal> createValues() {
    var source = TestDrivers.eighteenSound10NW650Supplied();

    var effectiveDriver = new EffectiveDriver(source.parameters(), source.limits(), source.characteristics());

    var resolver = new EffectiveVentedEnclosureValuesResolver<BigDecimal>(new ThieleSmallResolver(), EVALUATOR);

    return resolver.resolve(effectiveDriver, Volume.litres("30"), Frequency.hertz("60"), Area.squareCentimetres("114"),
        supplied(QFactor.of("70")), supplied(QFactor.of("7")), supplied(QFactor.of("60"))).orElseThrow();

  }
}
