package org.enclosurefx.physics;

import java.util.List;
import java.util.stream.Stream;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.function.ValueEvaluator;

public record FrequencySweep(
    Frequency minimum,
    Frequency maximum,
    int pointsPerOctave) {

  public <T> List<Frequency> frequencies(ValueEvaluator<T> evaluator) {
    var minimumHz = evaluator.apply(minimum.hertz());
    var maximumHz = evaluator.apply(maximum.hertz());

    var factor = evaluator.pow(
        evaluator.two(),
        evaluator.divide(
            evaluator.one(),
            evaluator.fromInt(pointsPerOctave)
        )
    );

    return Stream.iterate(
            minimumHz,
            frequency -> evaluator.compare(frequency, maximumHz) <= 0,
            frequency -> evaluator.multiply(frequency, factor)
        )
        .map(frequency ->
            Frequency.hertz(
                evaluator.toValue(frequency)
            )
        )
        .toList();
  }
}
