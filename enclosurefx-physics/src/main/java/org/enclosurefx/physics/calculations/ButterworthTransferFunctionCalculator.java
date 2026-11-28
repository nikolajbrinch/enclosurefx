package org.enclosurefx.physics.calculations;

import static org.enclosurefx.physics.math.Complex.complex;

import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.math.Complex;
import org.enclosurefx.physics.math.ComplexMath;

public final class ButterworthTransferFunctionCalculator<T> implements FilterTransferFunctionCalculator<T, ButterworthFilter> {

  private final ValueEvaluator<T> evaluator;
  private final ComplexMath<T> complexMath;

  public ButterworthTransferFunctionCalculator(ValueEvaluator<T> evaluator) {
    this.complexMath = new ComplexMath<>(evaluator);
    this.evaluator = evaluator;
  }

  public ComplexValue calculate(ButterworthFilter filter, Frequency frequency) {
    var frequencyHz = evaluator.apply(frequency.hertz());
    var cutoffHz = evaluator.apply(filter.cutoff().hertz());
    var x = evaluator.divide(frequencyHz, cutoffHz);

    var order = filter.order().value();
    var transfer = identity();

    if (order % 2 != 0) {
      transfer = complexMath.multiply(transfer, firstOrder(filter, x));
    }

    var secondOrderSections = order / 2;

    for (var section = 1; section <= secondOrderSections; section++) {
      transfer = complexMath.multiply(transfer, secondOrder(filter, x, butterworthCoefficient(order, section)));
    }

    return new ComplexValue(evaluator.toValue(transfer.real()), evaluator.toValue(transfer.imaginary()));
  }

  private Complex<T> firstOrder(ButterworthFilter filter, T x) {
    var x2 = evaluator.square(x);
    var denominator = evaluator.add(evaluator.one(), x2);

    return switch (filter.pass()) {
      case LOW -> complex(evaluator.divide(evaluator.one(), denominator), evaluator.divide(evaluator.negate(x), denominator));
      case HIGH -> complex(evaluator.divide(x2, denominator), evaluator.divide(x, denominator));
    };
  }

  private Complex<T> secondOrder(ButterworthFilter filter, T x, T a) {
    var x2 = evaluator.square(x);
    var denominatorReal = evaluator.subtract(evaluator.one(), x2);
    var denominatorImaginary = evaluator.multiply(a, x);
    var denominatorMagnitudeSquared = evaluator.add(evaluator.square(denominatorReal), evaluator.square(denominatorImaginary));

    var numeratorReal = switch (filter.pass()) {
      case LOW -> evaluator.one();
      case HIGH -> evaluator.negate(x2);
    };

    return complex(evaluator.divide(evaluator.multiply(numeratorReal, denominatorReal), denominatorMagnitudeSquared),
        evaluator.divide(evaluator.negate(evaluator.multiply(numeratorReal, denominatorImaginary)), denominatorMagnitudeSquared));
  }

  private T butterworthCoefficient(int order, int section) {
    var numerator = evaluator.multiply(evaluator.fromInt(2 * section - 1), evaluator.pi());
    var denominator = evaluator.fromInt(2 * order);
    var angle = evaluator.divide(numerator, denominator);

    return evaluator.multiply(evaluator.two(), evaluator.sin(angle));
  }

  private Complex<T> identity() {
    return new Complex<>(evaluator.one(), evaluator.fromInt(0));
  }

}
