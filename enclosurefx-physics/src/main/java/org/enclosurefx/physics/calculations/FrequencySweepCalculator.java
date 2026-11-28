package org.enclosurefx.physics.calculations;

import java.util.List;
import java.util.stream.Stream;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;

public final class FrequencySweepCalculator<T> {

  private final ValueEvaluator<T> evaluator;

  public FrequencySweepCalculator(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
  }

  public List<Frequency> calculate(FrequencySweep sweep) {
    var minimumHz = evaluator.apply(sweep.minimum().hertz());
    var maximumHz = evaluator.apply(sweep.maximum().hertz());

    var factor = evaluator.pow(evaluator.two(), evaluator.divide(evaluator.one(), evaluator.fromInt(sweep.pointsPerOctave())));

    return Stream.iterate(minimumHz, frequencyHz -> evaluator.compare(frequencyHz, maximumHz) <= 0,
        frequencyHz -> nextFrequency(frequencyHz, factor)).map(frequencyHz -> Frequency.hertz(evaluator.toValue(frequencyHz))).toList();
  }

  private T nextFrequency(T frequencyHz, T factor) {
    var next = evaluator.multiply(frequencyHz, factor);

    if (evaluator.compare(next, frequencyHz) <= 0) {
      throw new ArithmeticException("Frequency sweep does not progress");
    }

    return next;
  }
}
