package org.enclosurefx.physics.math;

import java.util.List;

import org.enclosurefx.math.function.ValueEvaluator;

public final class PolynomialMath<T> {

  private final ValueEvaluator<T> evaluator;
  private final ComplexMath<T> complexMath;

  public PolynomialMath(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
    this.complexMath = new ComplexMath<>(evaluator);
  }

  public Complex<T> evaluateImaginary(List<T> coefficients, T x) {

    if (coefficients.isEmpty()) {
      return complexMath.fromReal(evaluator.fromInt(0));
    }

    var jx = Complex.complex(evaluator.fromInt(0), x);

    var result = complexMath.fromReal(coefficients.getLast());

    for (int i = coefficients.size() - 2; i >= 0; i--) {
      result = complexMath.add(complexMath.multiply(result, jx), complexMath.fromReal(coefficients.get(i)));
    }

    return result;
  }
}
