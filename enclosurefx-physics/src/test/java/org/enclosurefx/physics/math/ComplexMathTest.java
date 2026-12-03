package org.enclosurefx.physics.math;

import static org.enclosurefx.physics.math.Complex.complex;

import java.math.BigDecimal;
import org.enclosurefx.math.Rational;
import org.enclosurefx.test.math.TestMath;
import org.junit.jupiter.api.Test;

final class ComplexMathTest {

  private final ComplexMath<BigDecimal> complexMath = new ComplexMath<>(TestMath.EVALUATOR);

  @Test
  void divide() {
    var numerator = complex(TestMath.evaluate(Rational.of(3)), TestMath.evaluate(Rational.of(4)));

    var denominator = complex(TestMath.evaluate(Rational.of(1)), TestMath.evaluate(Rational.of(-2)));

    var result = complexMath.divide(numerator, denominator);

    TestMath.assertBigDecimalCloseTo("-1", result.real(), "1E-20");

    TestMath.assertBigDecimalCloseTo("2", result.imaginary(), "1E-20");
  }

  @Test
  void bigDecimalComplexDivisionRetainsTwentyDigitAccuracy() {
    var evaluator = TestMath.EVALUATOR;
    var math = new ComplexMath<>(evaluator);
    var numerator = complex(BigDecimal.ONE, BigDecimal.ZERO);
    var denominator = complex(new BigDecimal("1.2"), new BigDecimal("-0.1"));

    var result = math.divide(numerator, denominator);

    TestMath.assertBigDecimalCloseTo(TestMath.evaluate(Rational.of(24, 29)),
        result.real(), "1E-20");
    TestMath.assertBigDecimalCloseTo(TestMath.evaluate(Rational.of(2, 29)),
        result.imaginary(), "1E-20");
  }

  @Test
  void reciprocal() {
    var math = new ComplexMath<>(TestMath.EVALUATOR);

    var value = complex(new BigDecimal("1"), new BigDecimal("2"));

    var result = math.reciprocal(value);

    TestMath.assertBigDecimalCloseTo("0.2", result.real(), "1E-20");

    TestMath.assertBigDecimalCloseTo("-0.4", result.imaginary(), "1E-20");
  }

  @Test
  void subtract() {
    var math = new ComplexMath<>(TestMath.EVALUATOR);

    var result = math.subtract(complex(TestMath.evaluate(Rational.of(5)), TestMath.evaluate(Rational.of(7))),
        complex(TestMath.evaluate(Rational.of(2)), TestMath.evaluate(Rational.of(3))));

    TestMath.assertBigDecimalCloseTo("3", result.real(), "1E-20");

    TestMath.assertBigDecimalCloseTo("4", result.imaginary(), "1E-20");
  }
}
