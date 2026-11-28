package org.enclosurefx.physics.math;

import static org.enclosurefx.physics.math.Complex.complex;

import java.math.BigDecimal;
import org.enclosurefx.math.Rational;
import org.enclosurefx.test.TestMath;
import org.junit.jupiter.api.Test;

final class ComplexMathTest {

  private final ComplexMath<java.math.BigDecimal> complexMath = new ComplexMath<>(TestMath.EVALUATOR);

  @Test
  void divide() {
    var numerator = complex(TestMath.evaluate(Rational.of(3)), TestMath.evaluate(Rational.of(4)));

    var denominator = complex(TestMath.evaluate(Rational.of(1)), TestMath.evaluate(Rational.of(-2)));

    var result = complexMath.divide(numerator, denominator);

    TestMath.assertBigDecimalCloseTo("-1", result.real(), "1E-20");

    TestMath.assertBigDecimalCloseTo("2", result.imaginary(), "1E-20");
  }

  @Test
  void complexMultiplicationUsesWideFusedProductsForDecimal128() {
    var evaluator = new org.enclosurefx.math.function.Decimal128Evaluator(20);
    var math = new ComplexMath<>(evaluator);
    var tiny = org.enclosurefx.math.fast.Decimal128.create("0.00000000000000000001", 20);
    var half = org.enclosurefx.math.fast.Decimal128.create("0.5", 20);
    var zero = org.enclosurefx.math.fast.Decimal128.create("0", 20);

    var result = math.multiply(complex(tiny, tiny), complex(half, half));
    org.junit.jupiter.api.Assertions.assertEquals(zero, result.real());
    org.junit.jupiter.api.Assertions.assertEquals(tiny, result.imaginary());
  }

  @Test
  void largeComplexDenominatorDoesNotOverflowDecimal128() {
    var evaluator = new org.enclosurefx.math.function.Decimal128Evaluator(20);
    var math = new ComplexMath<>(evaluator);
    var one = org.enclosurefx.math.fast.Decimal128.create("1", 20);
    var tenBillion = org.enclosurefx.math.fast.Decimal128.create("10000000000", 20);

    var result = math.divide(
        complex(one, one),
        complex(tenBillion, tenBillion));

    org.junit.jupiter.api.Assertions.assertEquals(
        0,
        result.real().compareTo(org.enclosurefx.math.fast.Decimal128.create("0.0000000001", 20)));
    org.junit.jupiter.api.Assertions.assertEquals(
        0,
        result.imaginary().compareTo(org.enclosurefx.math.fast.Decimal128.create("0", 20)));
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
