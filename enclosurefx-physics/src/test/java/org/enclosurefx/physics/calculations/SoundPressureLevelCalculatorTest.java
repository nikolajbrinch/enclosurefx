package org.enclosurefx.physics.calculations;

import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.enclosurefx.test.math.TestMath.assertValueCloseTo;

import org.enclosurefx.domain.quantity.ComplexQuantity;
import org.enclosurefx.domain.quantity.Pressure;
import org.enclosurefx.math.Values;
import org.junit.jupiter.api.Test;

class SoundPressureLevelCalculatorTest {

  private static final String TOLERANCE = "1E-15";

  private final SoundPressureLevelCalculator<java.math.BigDecimal> calculator =
      new SoundPressureLevelCalculator<>(EVALUATOR);

  @Test
  void referencePressureIsZeroDecibels() {
    assertSpl("0.000020", "0");
  }

  @Test
  void tenTimesReferencePressureIsTwentyDecibels() {
    assertSpl("0.000200", "20");
  }

  @Test
  void hundredTimesReferencePressureIsFortyDecibels() {
    assertSpl("0.002000", "40");
  }

  @Test
  void thousandTimesReferencePressureIsSixtyDecibels() {
    assertSpl("0.020000", "60");
  }

  @Test
  void tenThousandTimesReferencePressureIsEightyDecibels() {
    assertSpl("0.200000", "80");
  }

  @Test
  void oneHundredThousandTimesReferencePressureIsOneHundredDecibels() {
    assertSpl("2.000000", "100");
  }

  @Test
  void oneMillionTimesReferencePressureIsOneHundredTwentyDecibels() {
    assertSpl("20.000000", "120");
  }

  @Test
  void usesMagnitudeOfComplexPressure() {
    /*
     * |12 + j16| mPa = 20 mPa
     *
     * 20 mPa / 20 uPa = 1000
     *
     * SPL = 20 log10(1000) = 60 dB
     */
    var pressure =
        new ComplexQuantity<>(
            Pressure.pascals("0.012"),
            Pressure.pascals("0.016"));

    var result =
        calculator.calculate(pressure);

    assertValueCloseTo(
        Values.decimal("60"),
        result.decibels(),
        TOLERANCE);
  }

  private void assertSpl(
      String pressurePascals,
      String expectedDecibels) {

    var pressure =
        new ComplexQuantity<>(
            Pressure.pascals(pressurePascals),
            Pressure.pascals("0"));

    var result =
        calculator.calculate(pressure);

    assertValueCloseTo(
        Values.decimal(expectedDecibels),
        result.decibels(),
        TOLERANCE);
  }
}
