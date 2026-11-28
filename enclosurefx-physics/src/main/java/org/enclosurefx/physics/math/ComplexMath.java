package org.enclosurefx.physics.math;

import static org.enclosurefx.physics.math.Complex.complex;

import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.math.function.ValueEvaluator;

public final class ComplexMath<T> {

  private final ValueEvaluator<T> evaluator;

  public ComplexMath(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
  }

  public Complex<T> one() {
    return complex(evaluator.one(), evaluator.fromInt(0));
  }

  public Complex<T> fromValue(ComplexValue value) {
    return complex(evaluator.apply(value.real()), evaluator.apply(value.imaginary()));
  }

  public Complex<T> fromReal(T value) {
    return complex(value, evaluator.fromInt(0));
  }

  public ComplexValue toValue(Complex<T> value) {
    return new ComplexValue(evaluator.toValue(value.real()), evaluator.toValue(value.imaginary()));
  }

  public Complex<T> add(Complex<T> left, Complex<T> right) {
    return complex(evaluator.add(left.real(), right.real()), evaluator.add(left.imaginary(), right.imaginary()));
  }

  public Complex<T> subtract(Complex<T> left, Complex<T> right) {
    return complex(evaluator.subtract(left.real(), right.real()), evaluator.subtract(left.imaginary(), right.imaginary()));
  }

  public Complex<T> scale(Complex<T> value, T factor) {
    return complex(evaluator.multiply(value.real(), factor), evaluator.multiply(value.imaginary(), factor));
  }

  public Complex<T> multiply(Complex<T> left, Complex<T> right) {
    var real = evaluator.productDifference(left.real(), right.real(), left.imaginary(), right.imaginary());
    var imaginary = evaluator.productSum(left.real(), right.imaginary(), left.imaginary(), right.real());

    return complex(real, imaginary);
  }

  /**
   * Smith's scaled division avoids squaring potentially large denominators.
   * All operations remain in the selected numeric backend.
   */
  public Complex<T> divide(Complex<T> numerator, Complex<T> denominator) {
    var a = numerator.real();
    var b = numerator.imaginary();
    var c = denominator.real();
    var d = denominator.imaginary();
    var zero = evaluator.fromInt(0);

    if (evaluator.compare(c, zero) == 0 && evaluator.compare(d, zero) == 0) {
      throw new ArithmeticException("Complex division by zero");
    }

    if (evaluator.supportsUnscaledComplexDivision()) {
      var denominatorMagnitude = evaluator.productSum(c, c, d, d);
      var realNumerator = evaluator.productSum(a, c, b, d);
      var imaginaryNumerator = evaluator.productDifference(b, c, a, d);
      return complex(
          evaluator.divide(realNumerator, denominatorMagnitude),
          evaluator.divide(imaginaryNumerator, denominatorMagnitude));
    }

    var absoluteReal = evaluator.compare(c, zero) < 0 ? evaluator.negate(c) : c;
    var absoluteImaginary = evaluator.compare(d, zero) < 0 ? evaluator.negate(d) : d;

    if (evaluator.compare(absoluteReal, absoluteImaginary) >= 0) {
      var ratio = evaluator.divide(d, c);
      var divisor = evaluator.add(c, evaluator.multiply(d, ratio));
      var real = evaluator.divide(evaluator.add(a, evaluator.multiply(b, ratio)), divisor);
      var imaginary = evaluator.divide(evaluator.subtract(b, evaluator.multiply(a, ratio)), divisor);
      return complex(real, imaginary);
    }

    var ratio = evaluator.divide(c, d);
    var divisor = evaluator.add(d, evaluator.multiply(c, ratio));
    var real = evaluator.divide(evaluator.add(evaluator.multiply(a, ratio), b), divisor);
    var imaginary = evaluator.divide(evaluator.subtract(evaluator.multiply(b, ratio), a), divisor);
    return complex(real, imaginary);
  }

  public Complex<T> reciprocal(Complex<T> value) {
    return divide(one(), value);
  }

}
