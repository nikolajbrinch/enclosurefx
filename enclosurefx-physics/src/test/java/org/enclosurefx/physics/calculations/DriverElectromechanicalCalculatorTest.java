package org.enclosurefx.physics.calculations;

import static org.enclosurefx.physics.math.Complex.complex;

import org.enclosurefx.math.Rational;
import org.enclosurefx.test.math.TestMath;
import org.junit.jupiter.api.Test;

class DriverElectromechanicalCalculatorTest {

  @Test
  void calculatesElectromechanicalState() {
    var calculator =
        new DriverElectromechanicalCalculator<>(
            TestMath.EVALUATOR);

    var zero =
        TestMath.evaluate(Rational.ZERO);

    var one =
        TestMath.evaluate(Rational.ONE);

    var two =
        TestMath.evaluate(Rational.of(2));

    var state =
        calculator.calculate(
            one,                         // omega
            two,                         // Re
            zero,                        // Le
            one,                         // Mms
            one,                         // Cms
            one,                         // Rms
            two,                         // Bl
            complex(one, zero),          // Zbox = 1
            complex(
                TestMath.evaluate(Rational.of(8)),
                zero));                  // V = 8

    TestMath.assertBigDecimalCloseTo(
        "2",
        state.mechanicalImpedance().real(),
        "1E-20");

    TestMath.assertBigDecimalCloseTo(
        "0",
        state.mechanicalImpedance().imaginary(),
        "1E-20");

    TestMath.assertBigDecimalCloseTo(
        "4",
        state.electricalImpedance().real(),
        "1E-20");

    TestMath.assertBigDecimalCloseTo(
        "0",
        state.electricalImpedance().imaginary(),
        "1E-20");

    TestMath.assertBigDecimalCloseTo(
        "2",
        state.current().real(),
        "1E-20");

    TestMath.assertBigDecimalCloseTo(
        "0",
        state.current().imaginary(),
        "1E-20");

    TestMath.assertBigDecimalCloseTo(
        "2",
        state.driverVelocity().real(),
        "1E-20");

    TestMath.assertBigDecimalCloseTo(
        "0",
        state.driverVelocity().imaginary(),
        "1E-20");
  }
}
