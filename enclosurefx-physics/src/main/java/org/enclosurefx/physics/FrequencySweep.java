package org.enclosurefx.physics;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.function.ValueEvaluator;

/**
 * Geometric frequency sweep with inclusive, exact minimum and maximum
 * endpoints. Intermediate points use the evaluator's numeric backend.
 */
public record FrequencySweep(
    Frequency minimum,
    Frequency maximum,
    int pointsPerOctave) {

  public FrequencySweep {
    Objects.requireNonNull(minimum);
    Objects.requireNonNull(maximum);
    if (pointsPerOctave <= 0) {
      throw new IllegalArgumentException("pointsPerOctave must be positive");
    }
  }

  public <T> List<Frequency> frequencies(ValueEvaluator<T> evaluator) {
    Objects.requireNonNull(evaluator);

    var minimumHz = evaluator.apply(minimum.hertz());
    var maximumHz = evaluator.apply(maximum.hertz());
    if (evaluator.compare(minimumHz, evaluator.fromInt(0)) <= 0
        || evaluator.compare(maximumHz, minimumHz) < 0) {
      throw new IllegalArgumentException("Frequency sweep requires 0 < minimum <= maximum");
    }

    var frequencies = new ArrayList<Frequency>();
    frequencies.add(minimum);
    if (evaluator.compare(minimumHz, maximumHz) == 0) {
      return List.copyOf(frequencies);
    }

    var factor = evaluator.pow(
        evaluator.two(),
        evaluator.divide(evaluator.one(), evaluator.fromInt(pointsPerOctave)));
    if (evaluator.compare(factor, evaluator.one()) <= 0) {
      throw new ArithmeticException("Frequency sweep factor does not progress");
    }

    // Reserve at least half a logarithmic step for the exact upper endpoint.
    // This also avoids near-duplicate endpoints caused by rounding at grid points.
    var halfStepFactor = evaluator.sqrt(factor);
    var current = minimumHz;
    while (true) {
      var next = evaluator.multiply(current, factor);
      if (evaluator.compare(next, current) <= 0) {
        throw new ArithmeticException("Frequency sweep does not progress");
      }
      if (evaluator.compare(evaluator.multiply(next, halfStepFactor), maximumHz) >= 0) {
        break;
      }
      frequencies.add(Frequency.hertz(evaluator.toValue(next)));
      current = next;
    }

    // Preserve the supplied maximum exactly, without accumulating rounding
    // error from multiplicative stepping or adding a duplicate endpoint.
    frequencies.add(maximum);
    return List.copyOf(frequencies);
  }
}
