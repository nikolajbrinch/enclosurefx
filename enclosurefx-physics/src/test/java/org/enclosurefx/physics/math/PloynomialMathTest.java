package org.enclosurefx.physics.math;

import java.util.List;
import org.enclosurefx.math.Rational;
import org.enclosurefx.test.math.TestMath;
import org.junit.jupiter.api.Test;

class PloynomialMathTest {

  @Test
  void evaluateImaginary() {
    var polynomialMath =
        new PolynomialMath<>(TestMath.EVALUATOR);

    var result =
        polynomialMath.evaluateImaginary(
            List.of(
                TestMath.evaluate(Rational.of(2)),
                TestMath.evaluate(Rational.of(3)),
                TestMath.evaluate(Rational.of(4))),
            TestMath.evaluate(Rational.of(2)));

    TestMath.assertBigDecimalCloseTo(
        "-14",
        result.real(),
        "1E-20");

    TestMath.assertBigDecimalCloseTo(
        "6",
        result.imaginary(),
        "1E-20");
  }
}
