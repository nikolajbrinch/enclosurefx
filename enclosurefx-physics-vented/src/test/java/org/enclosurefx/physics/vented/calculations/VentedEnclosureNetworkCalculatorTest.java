package org.enclosurefx.physics.vented.calculations;

import org.enclosurefx.math.Rational;
import org.enclosurefx.test.math.TestMath;
import org.junit.jupiter.api.Test;

class VentedEnclosureNetworkCalculatorTest {

  @Test
  void calculatesVentImpedance() {
    var calculator = new VentedEnclosureNetworkCalculator<>(TestMath.EVALUATOR);

    var state = calculator.calculate(TestMath.evaluate(Rational.of(2)), TestMath.evaluate(Rational.of(1, 4)),
        TestMath.evaluate(Rational.of(1, 2)), TestMath.evaluate(Rational.ONE), TestMath.evaluate(Rational.of(1, 2)),
        TestMath.evaluate(Rational.ONE));

    var result = state.ventImpedance();

    TestMath.assertBigDecimalCloseTo("1", result.real(), "1E-20");

    TestMath.assertBigDecimalCloseTo("1", result.imaginary(), "1E-20");
  }

  @Test
  void calculatesBoxImpedance() {
    var calculator = new VentedEnclosureNetworkCalculator<>(TestMath.EVALUATOR);

    var state = calculator.calculate(TestMath.evaluate(Rational.of(2)), TestMath.evaluate(Rational.of(1, 4)),
        TestMath.evaluate(Rational.of(1, 2)), TestMath.evaluate(Rational.ONE), TestMath.evaluate(Rational.of(1, 2)),
        TestMath.evaluate(Rational.ONE));

    var result = state.boxImpedance();

    TestMath.assertBigDecimalCloseTo(TestMath.evaluate(Rational.of(24, 29)), result.real(), "1E-20");

    TestMath.assertBigDecimalCloseTo(TestMath.evaluate(Rational.of(2, 29)), result.imaginary(), "1E-20");
  }
}
