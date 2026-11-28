package org.enclosurefx.physics.calculations;

import org.enclosurefx.domain.quantity.ComplexQuantity;
import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.domain.quantity.Pressure;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.formulas.AcousticConstants;

public final class SoundPressureLevelCalculator<T> {

  private final ValueEvaluator<T> evaluator;

  public SoundPressureLevelCalculator(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
  }

  public Decibel calculate(ComplexQuantity<Pressure> pressure) {
    var real =
        evaluator.apply(
            pressure.real().pascals());

    var imaginary =
        evaluator.apply(
            pressure.imaginary().pascals());

    var magnitude =
        evaluator.hypot(
            real,
            imaginary);

    var reference =
        evaluator.apply(
            AcousticConstants.REFERENCE_SOUND_PRESSURE.pascals());

    var ratio =
        evaluator.divide(
            magnitude,
            reference);

    var spl =
        evaluator.multiply(
            evaluator.fromInt(20),
            evaluator.log10(ratio));

    return new Decibel(
        evaluator.toValue(spl));
  }
}
