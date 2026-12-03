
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
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

/**
 * Independent sealed counterpart to VentedPrecisionParityTest.
 *
 * Compares frequency response and phase-derived group delay across:
 * - Double
 * - BigDecimal with 34-digit precision
 * - BigDecimal with 40-digit precision
 *
 * Validates response magnitude against an independently evaluated
 * electromechanical network including Qa, Ql, Re, Le, Rms and Bl.
 *
 * The reference is deliberately calculated using primitive double
 * arithmetic rather than another application response calculator.
 */
final class SealedPrecisionParityTest {

  private static final FrequencySweep SWEEP =
      new FrequencySweep(
          Frequency.hertz("15"),
          Frequency.hertz("1000"),
          24);

  private record Curves(
      List<Double> frequencies,
      List<Double> response,
      List<Double> delay,
      List<Double> networkReference) {
  }

  @Test
  void sealedFrequencyResponseAndGroupDelayAgreeAcrossBackends() {

    var reference = calculate(
        new BigDecimalEvaluator(new MathContext(40)));

    assertParity(
        "Double",
        reference,
        calculate(new DoubleEvaluator()));

    assertParity(
        "BigDecimal(34)",
        reference,
        calculate(new BigDecimalEvaluator(MathContext.DECIMAL128)));

    // Compare the calculated response with an independent
    // electrical and mechanical network reference.
    for (int i = 0; i < reference.frequencies().size(); i++) {
      assertEquals(
          reference.networkReference().get(i),
          reference.response().get(i),
          1.0e-8,
          "Independent electromechanical network at sample " + i);
    }
  }

  private static <T> Curves calculate(ValueEvaluator<T> evaluator) {

    var driver = TestDrivers.eighteenSound10NW650Supplied();

    var values = new EffectiveSealedEnclosureValuesResolver<>(
        new ThieleSmallResolver(),
        evaluator)
        .resolve(
            driver.parameters(),
            Volume.litres("30"),
            supplied(QFactor.of("70")),
            supplied(QFactor.of("20")))
        .orElseThrow();

    var sweep = new FrequencySweepCalculator<>(evaluator);

    var transfer = new SealedTransferFunctionCalculator<>(
        sweep,
        evaluator);

    var response = new SealedFrequencyResponseCalculator<>(
        transfer,
        evaluator)
        .calculate(values, SWEEP)
        .response()
        .points();

    var groupDelay = new SealedGroupDelayCalculator<>(
        transfer,
        evaluator)
        .calculate(values, SWEEP)
        .response()
        .points();

    var frequencies = new ArrayList<Double>();
    var decibels = new ArrayList<Double>();
    var seconds = new ArrayList<Double>();
    var networkReference = new ArrayList<Double>();

    // Driver parameters
    double mms = evaluator.toDouble(values.driver().mms());
    double cms = evaluator.toDouble(values.driver().cms());
    double re = evaluator.toDouble(values.driver().re());
    double le = evaluator.toDouble(values.driver().le());
    double bl = evaluator.toDouble(values.driver().bl());
    double rms = evaluator.toDouble(values.driver().rms());

    // Enclosure parameters
    double cb = evaluator.toDouble(values.boxCompliance());
    double g = evaluator.toDouble(values.boxLeakageConductance());
    double rab = evaluator.toDouble(values.boxAbsorptionResistance());

    for (var point : response) {

      double frequency =
          evaluator.toDouble(point.frequency().hertz());

      frequencies.add(frequency);

      decibels.add(
          evaluator.toDouble(point.magnitude().decibels()));

      double omega = 2.0 * Math.PI * frequency;

      /*
       * Enclosure compliance and absorption:
       *
       * Zc = Rab - j/(omega*Cb)
       *
       * Leakage conductance Gl is parallel:
       *
       * Ybox = Gl + 1/Zc
       * Zbox = 1/Ybox
       */
      double complianceReactance = 1.0 / (omega * cb);

      double complianceDenominator =
          rab * rab
              + complianceReactance * complianceReactance;

      double admittanceReal =
          g + rab / complianceDenominator;

      double admittanceImaginary =
          complianceReactance / complianceDenominator;

      double admittanceMagnitudeSquared =
          admittanceReal * admittanceReal
              + admittanceImaginary * admittanceImaginary;

      double boxReal =
          admittanceReal / admittanceMagnitudeSquared;

      double boxImaginary =
          -admittanceImaginary / admittanceMagnitudeSquared;

      /*
       * Driver mechanical impedance:
       *
       * Zm = Rms + j(omega*Mms - 1/(omega*Cms)) + Zbox
       */
      double mechanicalReal = rms + boxReal;

      double mechanicalImaginary =
          omega * mms
              - 1.0 / (omega * cms)
              + boxImaginary;

      /*
       * Electromechanical transfer:
       *
       *                 j*omega*Mms*Re
       * H = ---------------------------------------
       *     (Re + j*omega*Le)*Zm + Bl^2
       *
       * Includes voice-coil inductance and both box losses.
       */
      double denominatorReal =
          re * mechanicalReal
              - omega * le * mechanicalImaginary
              + bl * bl;

      double denominatorImaginary =
          re * mechanicalImaginary
              + omega * le * mechanicalReal;

      double magnitude =
          omega * mms * re
              / Math.hypot(
              denominatorReal,
              denominatorImaginary);

      networkReference.add(
          20.0 * Math.log10(magnitude));
    }

    for (var point : groupDelay) {
      seconds.add(
          evaluator.toDouble(point.value().seconds()));
    }

    return new Curves(
        frequencies,
        decibels,
        seconds,
        networkReference);
  }

  private static void assertParity(
      String name,
      Curves expected,
      Curves actual) {

    assertTrue(expected.response().size() > 100);

    assertEquals(
        expected.response().size(),
        actual.response().size(),
        name + " response count");

    assertEquals(
        expected.delay().size(),
        actual.delay().size(),
        name + " delay count");

    for (int i = 0; i < actual.response().size(); i++) {

      assertEquals(
          expected.frequencies().get(i),
          actual.frequencies().get(i),
          1.0e-4,
          name + " frequency sample " + i);

      assertTrue(
          Double.isFinite(actual.response().get(i)),
          name + " response not finite at sample " + i);

      assertEquals(
          expected.response().get(i),
          actual.response().get(i),
          0.02,
          name + " response sample " + i);
    }

    for (int i = 0; i < actual.delay().size(); i++) {

      assertTrue(
          Double.isFinite(actual.delay().get(i)),
          name + " delay not finite at sample " + i);

      assertEquals(
          expected.delay().get(i),
          actual.delay().get(i),
          0.0001,
          name + " group delay sample " + i);
    }
  }
}
