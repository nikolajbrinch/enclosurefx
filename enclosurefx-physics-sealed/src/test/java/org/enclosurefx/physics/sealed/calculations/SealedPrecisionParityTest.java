package org.enclosurefx.physics.sealed.calculations;

import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.fast.Decimal128;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.function.Decimal128Evaluator;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.test.TestDrivers;
import org.junit.jupiter.api.Test;

/**
 * Independent sealed counterpart to VentedPrecisionParityTest.
 * Compare both response and phase-derived group delay across the three
 * numeric backends; check response against the closed-form second-order
 * high-pass magnitude, not against another application implementation.
 */
final class SealedPrecisionParityTest {
  private static final FrequencySweep SWEEP =
      new FrequencySweep(Frequency.hertz("15"), Frequency.hertz("1000"), 24);

  private record Curves(List<Double> frequencies, List<Double> response,
                        List<Double> delay, double fc, double qtc) {}

  @Test
  void sealedFrequencyResponseAndGroupDelayAgreeAcrossBackends() {
    var reference = calculate(new BigDecimalEvaluator(new MathContext(40)));
    assertParity("Double", reference, calculate(new DoubleEvaluator()));
    assertParity("Decimal128", reference,
        calculate(new Decimal128Evaluator(Decimal128.DEFAULT_SCALE)));

    // Analytical high-pass: |H|^2 = r^4 / ((1-r^2)^2 + r^2/Qtc^2).
    // This is deliberately evaluated using primitive Math rather than
    // the project's sealed frequency-response calculator.
    for (int i = 0; i < reference.frequencies().size(); i++) {
      double r = reference.frequencies().get(i) / reference.fc();
      double r2 = r * r;
      double magnitudeSquared = r2 * r2
          / ((1 - r2) * (1 - r2) + r2 / (reference.qtc() * reference.qtc()));
      double expectedDb = 10 * Math.log10(magnitudeSquared);
      assertEquals(expectedDb, reference.response().get(i), 1.0e-8,
          "independent analytical sealed response at sample " + i);
    }
  }

  private static <T> Curves calculate(ValueEvaluator<T> evaluator) {
    var driver = TestDrivers.eighteenSound10NW650Supplied();
    var values = new EffectiveSealedEnclosureValuesResolver<>(
        new ThieleSmallResolver(), evaluator)
        .resolve(driver.parameters(), Volume.litres("30"),
            supplied(QFactor.of("70")), supplied(QFactor.of("20")))
        .orElseThrow();
    var sweep = new FrequencySweepCalculator<>(evaluator);
    var transfer = new SealedTransferFunctionCalculator<>(sweep, evaluator);
    var response = new SealedFrequencyResponseCalculator<>(sweep, evaluator)
        .calculate(values, SWEEP).response().points();
    var groupDelay = new SealedGroupDelayCalculator<>(transfer, evaluator)
        .calculate(values, SWEEP).response().points();
    var frequencies = new ArrayList<Double>();
    var decibels = new ArrayList<Double>();
    var seconds = new ArrayList<Double>();
    for (var point : response) {
      frequencies.add(evaluator.toDouble(point.frequency().hertz()));
      decibels.add(evaluator.toDouble(point.magnitude().decibels()));
    }
    for (var point : groupDelay) {
      seconds.add(evaluator.toDouble(point.value().seconds()));
    }
    return new Curves(frequencies, decibels, seconds,
        evaluator.toDouble(values.systemResonance()), evaluator.toDouble(values.qtc()));
  }

  private static void assertParity(String name, Curves expected, Curves actual) {
    assertTrue(expected.response().size() > 100);
    assertEquals(expected.response().size(), actual.response().size(),
        name + " response count");
    assertEquals(expected.delay().size(), actual.delay().size(),
        name + " delay count");
    for (int i = 0; i < actual.response().size(); i++) {
      assertEquals(expected.frequencies().get(i), actual.frequencies().get(i),
          1.0e-4, name + " frequency sample " + i);
      assertTrue(Double.isFinite(actual.response().get(i)),
          name + " response not finite at sample " + i);
      assertEquals(expected.response().get(i), actual.response().get(i),
          0.02, name + " response sample " + i);
    }
    for (int i = 0; i < actual.delay().size(); i++) {
      assertTrue(Double.isFinite(actual.delay().get(i)),
          name + " delay not finite at sample " + i);
      assertEquals(expected.delay().get(i), actual.delay().get(i),
          0.0001, name + " group delay sample " + i);
    }
  }
}
