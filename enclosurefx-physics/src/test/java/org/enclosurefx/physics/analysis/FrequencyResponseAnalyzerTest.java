package org.enclosurefx.physics.analysis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.Values;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.enclosurefx.physics.FrequencyResponse;
import org.enclosurefx.physics.FrequencyResponsePoint;
import org.junit.jupiter.api.Test;

class FrequencyResponseAnalyzerTest {

  private final DoubleEvaluator evaluator = new DoubleEvaluator();

  private final FrequencyResponseAnalyzer<Double> analyzer = new FrequencyResponseAnalyzer<>(evaluator);

  private final DecibelResponseAnalyzer<Double> responseAnalyzer = new DecibelResponseAnalyzer<>(evaluator);

  @Test
  void findsF3F6AndF10() {
    var response = new FrequencyResponse(
        List.of(point("20", "-20"), point("40", "-10"), point("80", "-6"), point("160", "-3"), point("320", "0")));

    var metrics = analyzer.analyze(response);

    assertEquals(160.0, evaluator.applyAsDouble(metrics.f3().hertz()), 1e-9);

    assertEquals(80.0, evaluator.applyAsDouble(metrics.f6().hertz()), 1e-9);

    assertEquals(40.0, evaluator.applyAsDouble(metrics.f10().hertz()), 1e-9);
  }

  @Test
  void interpolatesCrossingOnLogFrequencyAxis() {
    var response = new FrequencyResponse(List.of(point("100", "-8"), point("200", "-4")));

    var crossing = responseAnalyzer.lowerFrequencyCrossing(response.points(), new Decibel(Values.decimal("-6")));

    var frequency = evaluator.applyAsDouble(crossing.hertz());

    /*
     * -6 dB lies halfway between -8 and -4 dB.
     *
     * With logarithmic frequency interpolation:
     *
     * sqrt(100 * 200) = 141.421356...
     */
    assertEquals(Math.sqrt(100.0 * 200.0), frequency, 1e-9);
  }

  @Test
  void returnsNullWhenCrossingIsMissing() {
    var response = new FrequencyResponse(List.of(
        point("20", "-8"),
        point("40", "-6"),
        point("80", "-3"),
        point("160", "0")

    ));

    var metrics = analyzer.analyze(response);

    assertEquals(0, evaluator.compare(
        evaluator.apply(metrics.f3().hertz()),
        evaluator.apply(Frequency.hertz("80").hertz())
    ));

    assertEquals(0, evaluator.compare(
        evaluator.apply(metrics.f6().hertz()),
        evaluator.apply(Frequency.hertz("40").hertz())

    ));
    assertNull(metrics.f10());
  }

  private FrequencyResponsePoint point(String frequencyHz, String decibels) {
    return new FrequencyResponsePoint(Frequency.hertz(frequencyHz), new Decibel(Values.decimal(decibels)));
  }
}
