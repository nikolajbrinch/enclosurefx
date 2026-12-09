package org.enclosurefx.physics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.MathContext;
import java.util.List;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.junit.jupiter.api.Test;

final class FrequencySweepTest {

  private static final DoubleEvaluator DOUBLE = new DoubleEvaluator();
  private static final BigDecimalEvaluator PRECISE = new BigDecimalEvaluator(MathContext.DECIMAL128);

  @Test
  void audioSweepIncludesExactEndpointsWithBothNumericBackends() {
    assertInclusiveIncreasing(FrequencySweeps.AUDIO, DOUBLE);
    assertInclusiveIncreasing(FrequencySweeps.AUDIO, PRECISE);
  }

  @Test
  void audioSweepKeepsAtLeastHalfStepBeforeMaximum() {
    assertEquals(288, FrequencySweeps.AUDIO.frequencies(DOUBLE).size());
    assertEquals(288, FrequencySweeps.AUDIO.frequencies(PRECISE).size());
    assertHalfStepSpacing(FrequencySweeps.AUDIO, DOUBLE);
    assertHalfStepSpacing(FrequencySweeps.AUDIO, PRECISE);
  }

  @Test
  void exactGridEndpointsDoNotProduceNearDuplicatesAcrossBackends() {
    for (var sweep : List.of(
        new FrequencySweep(Frequency.hertz("20"), Frequency.hertz("20480"), 24),
        new FrequencySweep(Frequency.hertz("1"), Frequency.hertz("1024"), 3))) {
      assertInclusiveIncreasing(sweep, DOUBLE);
      assertInclusiveIncreasing(sweep, PRECISE);
      assertHalfStepSpacing(sweep, DOUBLE);
      assertHalfStepSpacing(sweep, PRECISE);
      assertEquals(sweep.frequencies(DOUBLE).size(), sweep.frequencies(PRECISE).size(),
          "Backends must have the same number of samples in these regression ranges");
    }
  }

  @Test
  void rangeNarrowerThanHalfStepContainsOnlyExactEndpoints() {
    var sweep = new FrequencySweep(Frequency.hertz("100"), Frequency.hertz("101"), 24);
    assertInclusiveIncreasing(sweep, DOUBLE);
    assertInclusiveIncreasing(sweep, PRECISE);
    assertEquals(2, sweep.frequencies(DOUBLE).size());
    assertEquals(2, sweep.frequencies(PRECISE).size());
  }

  @Test
  void exactOctaveEndpointIsIncludedOnlyOnce() {
    var sweep = new FrequencySweep(Frequency.hertz("100"), Frequency.hertz("200"), 1);
    assertInclusiveIncreasing(sweep, DOUBLE);
    assertInclusiveIncreasing(sweep, PRECISE);
    assertEquals(2, sweep.frequencies(DOUBLE).size());
    assertEquals(2, sweep.frequencies(PRECISE).size());
  }

  @Test
  void onePointSweepIncludesMinimumAndMaximumOnlyOnce() {
    var sweep = new FrequencySweep(Frequency.hertz("1000"), Frequency.hertz("1000"), 24);
    for (var evaluator : List.<ValueEvaluator<?>>of(DOUBLE, PRECISE)) {
      var frequencies = sweep.frequencies(evaluator);
      assertEquals(1, frequencies.size());
      assertSame(sweep.minimum(), frequencies.getFirst());
    }
  }

  @Test
  void narrowAndNonOctaveRangesAreStrictlyIncreasing() {
    for (var sweep : List.of(
        new FrequencySweep(Frequency.hertz("100"), Frequency.hertz("101"), 24),
        new FrequencySweep(Frequency.hertz("5"), Frequency.hertz("17000"), 24),
        new FrequencySweep(Frequency.hertz("10"), Frequency.hertz("1000"), 6))) {
      assertInclusiveIncreasing(sweep, DOUBLE);
      assertInclusiveIncreasing(sweep, PRECISE);
    }
  }

  @Test
  void calculatorDelegatesToExactlyTheSameSweepImplementation() {
    for (var sweep : List.of(FrequencySweeps.AUDIO,
        new FrequencySweep(Frequency.hertz("20"), Frequency.hertz("200"), 12))) {
      assertEquals(sweep.frequencies(DOUBLE), new FrequencySweepCalculator<>(DOUBLE).calculate(sweep));
      assertEquals(sweep.frequencies(PRECISE), new FrequencySweepCalculator<>(PRECISE).calculate(sweep));
    }
  }

  @Test
  void invalidFrequencyRangesAndResolutionAreRejected() {
    assertThrows(IllegalArgumentException.class,
        () -> new FrequencySweep(Frequency.hertz("5"), Frequency.hertz("20000"), 0));
    assertThrows(IllegalArgumentException.class,
        () -> new FrequencySweep(Frequency.hertz("0"), Frequency.hertz("10"), 24).frequencies(DOUBLE));
    assertThrows(IllegalArgumentException.class,
        () -> new FrequencySweep(Frequency.hertz("100"), Frequency.hertz("10"), 24).frequencies(PRECISE));
  }

  private static <T> void assertHalfStepSpacing(FrequencySweep sweep, ValueEvaluator<T> evaluator) {
    var values = sweep.frequencies(evaluator);
    var halfStepRatio = Math.pow(2.0, 1.0 / (2.0 * sweep.pointsPerOctave()));
    var entireRange = evaluator.toDouble(sweep.maximum().hertz())
        / evaluator.toDouble(sweep.minimum().hertz());
    if (entireRange < halfStepRatio) {
      assertEquals(2, values.size(), "A sub-half-step range has only exact endpoints");
      return;
    }
    for (int i = 1; i < values.size(); i++) {
      var previous = evaluator.toDouble(values.get(i - 1).hertz());
      var current = evaluator.toDouble(values.get(i).hertz());
      assertTrue(current / previous >= halfStepRatio * (1.0 - 1e-12),
          "Adjacent frequencies closer than half a geometric step at index " + i);
    }
  }

  private static <T> void assertInclusiveIncreasing(FrequencySweep sweep, ValueEvaluator<T> evaluator) {
    var values = sweep.frequencies(evaluator);
    assertTrue(!values.isEmpty());
    assertSame(sweep.minimum(), values.getFirst(), "Minimum must be supplied exactly");
    assertSame(sweep.maximum(), values.getLast(), "Maximum must be supplied exactly");

    T previous = evaluator.apply(values.getFirst().hertz());
    for (int i = 1; i < values.size(); i++) {
      T current = evaluator.apply(values.get(i).hertz());
      assertTrue(evaluator.compare(current, previous) > 0,
          "Frequency sweep must increase without duplicate samples at index " + i);
      previous = current;
    }
  }
}
