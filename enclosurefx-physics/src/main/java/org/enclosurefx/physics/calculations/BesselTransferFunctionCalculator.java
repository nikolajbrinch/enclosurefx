package org.enclosurefx.physics.calculations;

import static org.enclosurefx.physics.math.Complex.complex;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.enclosurefx.domain.filter.BesselFilter;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.math.Complex;

public final class BesselTransferFunctionCalculator<T>
    implements FilterTransferFunctionCalculator<T, BesselFilter> {

  private static final int MAX_ORDER = 8;
  private static final int NORMALIZATION_ITERATIONS = 180;

  private static final long[][] COEFFICIENTS = coefficients();

  private final ValueEvaluator<T> evaluator;
  private final ConcurrentMap<Integer, T> normalizationFactors =
      new ConcurrentHashMap<>();

  public BesselTransferFunctionCalculator(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
  }

  @Override
  public ComplexValue calculate(BesselFilter filter, Frequency frequency) {
    var frequencyHz = evaluator.apply(frequency.hertz());
    var cutoffHz = evaluator.apply(filter.cutoff().hertz());

    if (evaluator.compare(cutoffHz, evaluator.fromInt(0)) <= 0) {
      throw new IllegalArgumentException("Bessel cutoff must be positive");
    }

    if (evaluator.compare(frequencyHz, evaluator.fromInt(0)) < 0) {
      throw new IllegalArgumentException("Frequency must be non-negative");
    }

    var order = filter.order().value();

    if (order < 1 || order > MAX_ORDER) {
      throw new IllegalArgumentException("Unsupported Bessel order: " + order);
    }

    if (evaluator.compare(frequencyHz, evaluator.fromInt(0)) == 0) {
      return switch (filter.pass()) {
        case LOW -> value(evaluator.one(), evaluator.fromInt(0));
        case HIGH -> value(evaluator.fromInt(0), evaluator.fromInt(0));
      };
    }

    var x = evaluator.divide(frequencyHz, cutoffHz);
    var alpha = normalizationFactors.computeIfAbsent(
        order,
        this::calculateNormalization);

    /*
     * Low-pass:
     *
     * s = j * alpha * f / fc
     *
     * High-pass:
     *
     * s = alpha * fc / (j * f)
     *   = -j * alpha / x
     */
    var imaginary = switch (filter.pass()) {
      case LOW -> evaluator.multiply(alpha, x);
      case HIGH -> evaluator.negate(evaluator.divide(alpha, x));
    };

    var s = complex(evaluator.fromInt(0), imaginary);

    var denominator = evaluatePolynomial(order, s);
    var numerator = evaluator.fromInt(
        Math.toIntExact(COEFFICIENTS[order][0]));

    /*
     * H(s) = theta(0) / theta(s)
     *
     * theta(0) is real.
     */
    var magnitudeSquared = evaluator.add(
        evaluator.square(denominator.real()),
        evaluator.square(denominator.imaginary()));

    var real = evaluator.divide(
        evaluator.multiply(numerator, denominator.real()),
        magnitudeSquared);

    var imaginaryPart = evaluator.divide(
        evaluator.negate(
            evaluator.multiply(numerator, denominator.imaginary())),
        magnitudeSquared);

    return value(real, imaginaryPart);
  }

  /*
   * Evaluate the reverse Bessel polynomial using Horner's method.
   *
   * theta_n(s) = c0 + c1*s + ... + cn*s^n
   */
  private Complex<T> evaluatePolynomial(int order, Complex<T> s) {
    var coefficients = COEFFICIENTS[order];

    var real = evaluator.fromInt(
        Math.toIntExact(coefficients[order]));

    var imaginary = evaluator.fromInt(0);

    for (var k = order - 1; k >= 0; k--) {
      var nextReal = evaluator.subtract(
          evaluator.multiply(real, s.real()),
          evaluator.multiply(imaginary, s.imaginary()));

      var nextImaginary = evaluator.add(
          evaluator.multiply(real, s.imaginary()),
          evaluator.multiply(imaginary, s.real()));

      real = evaluator.add(
          nextReal,
          evaluator.fromInt(Math.toIntExact(coefficients[k])));

      imaginary = nextImaginary;
    }

    return complex(real, imaginary);
  }

  /*
   * Find alpha such that:
   *
   * |theta_n(j*alpha)|^2 = 2 * theta_n(0)^2
   *
   * Consequently:
   *
   * |H(j*alpha)|^2 = 1/2
   *
   * This provides -3 dB normalization.
   */
  private T calculateNormalization(int order) {
    var numerator = evaluator.fromInt(
        Math.toIntExact(COEFFICIENTS[order][0]));

    var target = evaluator.multiply(
        evaluator.two(),
        evaluator.square(numerator));

    var lower = evaluator.fromInt(0);
    var upper = evaluator.fromInt(order * 2);

    for (var i = 0; i < NORMALIZATION_ITERATIONS; i++) {
      var midpoint = evaluator.divide(
          evaluator.add(lower, upper),
          evaluator.two());

      if (evaluator.compare(midpoint, lower) == 0
          || evaluator.compare(midpoint, upper) == 0) {
        return midpoint;
      }

      var polynomial = evaluatePolynomial(
          order,
          complex(evaluator.fromInt(0), midpoint));

      var magnitudeSquared = evaluator.add(
          evaluator.square(polynomial.real()),
          evaluator.square(polynomial.imaginary()));

      if (evaluator.compare(magnitudeSquared, target) < 0) {
        lower = midpoint;
      } else {
        upper = midpoint;
      }
    }

    return evaluator.divide(
        evaluator.add(lower, upper),
        evaluator.two());
  }

  /*
   * Reverse Bessel polynomials:
   *
   * theta_0(s) = 1
   * theta_1(s) = s + 1
   *
   * theta_n(s) =
   *   (2n - 1) * theta_(n-1)(s)
   *   + s^2 * theta_(n-2)(s)
   *
   * Coefficients are stored in ascending power order.
   */
  private static long[][] coefficients() {
    var result = new long[MAX_ORDER + 1][];

    result[0] = new long[]{1};
    result[1] = new long[]{1, 1};

    for (var order = 2; order <= MAX_ORDER; order++) {
      var coefficients = new long[order + 1];

      for (var k = 0; k < order; k++) {
        coefficients[k] = Math.multiplyExact(
            2L * order - 1,
            result[order - 1][k]);
      }

      for (var k = 2; k <= order; k++) {
        coefficients[k] = Math.addExact(
            coefficients[k],
            result[order - 2][k - 2]);
      }

      result[order] = coefficients;
    }

    return result;
  }

  private ComplexValue value(T real, T imaginary) {
    return new ComplexValue(
        evaluator.toValue(real),
        evaluator.toValue(imaginary));
  }
}
