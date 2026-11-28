package org.enclosurefx.physics.vented.calculations;

import java.util.ArrayList;
import java.util.List;

import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.math.ComplexMath;
import org.enclosurefx.physics.math.PolynomialMath;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.physics.vented.VentedTransferFunctionPoint;
import org.enclosurefx.physics.vented.VentedTransferFunctionResponse;

public final class VentedTransferFunctionCalculator<T> {

  private final FrequencySweepCalculator<T> sweepCalculator;
  private final ValueEvaluator<T> evaluator;
  private final ComplexMath<T> complexMath;
  private final PolynomialMath<T> polynomialMath;

  public VentedTransferFunctionCalculator(FrequencySweepCalculator<T> sweepCalculator, ValueEvaluator<T> evaluator) {
    this.sweepCalculator = sweepCalculator;
    this.evaluator = evaluator;
    this.complexMath = new ComplexMath<>(evaluator);
    this.polynomialMath = new PolynomialMath<>(evaluator);
  }

  public VentedTransferFunctionResponse calculate(EffectiveVentedEnclosureValues<T> values, FrequencySweep sweep) {
    var fs = values.driver().parameters().fs();

    /*
     * Vented-box transfer function:
     *
     *              b3*s^3 + b4*s^4
     * H(s) = --------------------------------
     *        a0 + a1*s + a2*s^2
     *           + a3*s^3 + a4*s^4
     */
    var zero = evaluator.fromInt(0);
    var numeratorCoefficients = List.of(zero, zero, zero, values.b3(), values.b4());
    var denominatorCoefficients = List.of(values.a0(), values.a1(), values.a2(), values.a3(), values.a4());
    var frequencies = sweepCalculator.calculate(sweep);
    var points = new ArrayList<VentedTransferFunctionPoint>(frequencies.size());

    for (var frequency : frequencies) {
      /*
       * Normalized frequency:
       *
       * x = f / Fs
       */
      var x = evaluator.divide(evaluator.apply(frequency.hertz()), fs);
      var numerator = polynomialMath.evaluateImaginary(numeratorCoefficients, x);
      var denominator = polynomialMath.evaluateImaginary(denominatorCoefficients, x);
      var response = complexMath.divide(numerator, denominator);

      points.add(new VentedTransferFunctionPoint(frequency, complexMath.toValue(response)));
    }

    return new VentedTransferFunctionResponse(points);
  }
}
