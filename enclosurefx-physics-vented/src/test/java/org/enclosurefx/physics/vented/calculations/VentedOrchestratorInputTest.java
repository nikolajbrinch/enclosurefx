package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.MathContext;
import java.util.List;
import java.util.concurrent.Executors;
import org.enclosurefx.domain.driver.LoudspeakerDriver;
import org.enclosurefx.domain.enclosure.EnclosureLossMode;
import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.FilterEntry;
import org.enclosurefx.domain.filter.FilterId;
import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.loudspeaker.DriverConfigurations;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.domain.loudspeaker.DriverSelection;
import org.enclosurefx.domain.loudspeaker.Loudspeaker;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.domain.port.FreeTermination;
import org.enclosurefx.domain.port.FlushTermination;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.domain.signal.Signal;
import org.enclosurefx.kernel.DefaultKernel;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.calculations.DesignCalculation;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

/** End-to-end input availability contract for vented and both numerical engines. */
final class VentedOrchestratorInputTest {

  @Test
  void missingSignalOrVoltageDoesNotSuppressVoltageIndependentCurves() {
    verifyMissingVoltage(new DoubleEvaluator());
    verifyMissingVoltage(new BigDecimalEvaluator(MathContext.DECIMAL128));
  }

  private static <T> void verifyMissingVoltage(ValueEvaluator<T> evaluator) {
    try (var kernel = new DefaultKernel(Executors.newVirtualThreadPerTaskExecutor())) {
      var orchestrator = VentedParallelCalculationsOrchestratorFactory.create(kernel, evaluator);
      for (var signal : List.<ParameterValue<Signal>>of(missing(), supplied(new Signal(missing())))) {
        var result = orchestrator.calculate(design(signal, List.of(), defaultEnclosure(), referenceDriver()));
        assertNotNull(result.frequencyResponse());
        assertNotNull(result.groupDelay());
        assertNotNull(result.impedance());
        assertFalse(result.frequencyResponse().stage().toCompletableFuture().join().response().points().isEmpty());
        assertFalse(result.groupDelay().stage().toCompletableFuture().join().response().points().isEmpty());
        assertFalse(result.impedance().stage().toCompletableFuture().join().response().points().isEmpty());
        assertNull(result.current());
        assertNull(result.power());
        assertNull(result.excursion());
        assertNull(result.spl());
        assertNull(result.portVelocity());
      }
    }
  }

  @Test
  void zeroVoltagePreservesZeroValuedCurvesButOmitsUndefinedSpl() {
    verifyZeroVoltage(new DoubleEvaluator());
    verifyZeroVoltage(new BigDecimalEvaluator(MathContext.DECIMAL128));
  }

  private static <T> void verifyZeroVoltage(ValueEvaluator<T> evaluator) {
    try (var kernel = new DefaultKernel(Executors.newVirtualThreadPerTaskExecutor())) {
      var result = VentedParallelCalculationsOrchestratorFactory.create(kernel, evaluator)
          .calculate(design(supplied(new Signal(supplied(Voltage.volts("0")))), List.of(),
              defaultEnclosure(), referenceDriver()));
      assertNotNull(result.frequencyResponse());
      assertNotNull(result.groupDelay());
      assertNotNull(result.impedance());
      assertNotNull(result.current());
      assertNotNull(result.power());
      assertNotNull(result.excursion());
      assertNull(result.spl(), "SPL of zero pressure is not finite");
      assertFalse(result.impedance().stage().toCompletableFuture().join().response().points().isEmpty());
      var decimal = new BigDecimalEvaluator(DecimalMath.MC);
      var currents = result.current().stage().toCompletableFuture().join().response().points();
      var powers = result.power().stage().toCompletableFuture().join().response().points();
      var excursions = result.excursion().stage().toCompletableFuture().join().response().points();
      assertFalse(currents.isEmpty());
      assertTrue(currents.stream().allMatch(p -> decimal.apply(p.current().amperes()).signum() == 0));
      assertTrue(powers.stream().allMatch(p -> decimal.apply(p.power().watts()).signum() == 0));
      assertTrue(excursions.stream().allMatch(p -> decimal.apply(p.excursion().metres()).signum() == 0));
      assertNotNull(result.portVelocity());
      var velocities = result.portVelocity().stage().toCompletableFuture().join().response().points();
      assertTrue(velocities.stream().allMatch(p -> decimal.apply(p.velocity().metresPerSecond()).signum() == 0));
    }
  }

  @Test
  void missingDriverVolumeOrCombinedQbHasNoCurves() {
    verifyIncomplete(new DoubleEvaluator());
    verifyIncomplete(new BigDecimalEvaluator(MathContext.DECIMAL128));
  }

  private static <T> void verifyIncomplete(ValueEvaluator<T> evaluator) {
    try (var kernel = new DefaultKernel(Executors.newVirtualThreadPerTaskExecutor())) {
      var orchestrator = VentedParallelCalculationsOrchestratorFactory.create(kernel, evaluator);
      var signal = supplied(new Signal(supplied(Voltage.volts("2.83"))));
      var full = design(signal, List.of(), defaultEnclosure(), referenceDriver());
      assertEmpty(orchestrator.calculate(full.withLoudspeaker(full.loudspeaker().withoutDriver())));
      var enclosure = defaultEnclosure().withNetVolume(missing());
      assertEmpty(orchestrator.calculate(design(signal, List.of(), enclosure, referenceDriver())));
      var combined = defaultEnclosure().withLosses(defaultEnclosure().losses()
          .withMode(EnclosureLossMode.COMBINED));
      assertEmpty(orchestrator.calculate(design(signal, List.of(), combined, referenceDriver())));
    }
  }

  @Test
  void impossibleQtsWithoutQesIsNotEvaluatedAsAPhysicalCurve() {
    verifyInvalidQ(new DoubleEvaluator());
    verifyInvalidQ(new BigDecimalEvaluator(MathContext.DECIMAL128));
  }

  private static <T> void verifyInvalidQ(ValueEvaluator<T> evaluator) {
    try (var kernel = new DefaultKernel(Executors.newVirtualThreadPerTaskExecutor())) {
      var orchestrator = VentedParallelCalculationsOrchestratorFactory.create(kernel, evaluator);
      var signal = supplied(new Signal(supplied(Voltage.volts("2.83"))));
      var source = TestDrivers.eighteenSound10NW650Supplied();
      for (var qts : List.of("8", "9")) {
        var parameters = source.parameters().withQes(missing())
            .withQts(supplied(QFactor.of(qts)));
        var invalid = new LoudspeakerDriver(source.manufacturer(), source.model(), source.active(),
            source.nominalDiameter(), source.nominalImpedance(), parameters,
            source.limits(), source.characteristics());
        assertEmpty(orchestrator.calculate(design(signal, List.of(), defaultEnclosure(), invalid)));
      }
    }
  }

  @Test
  void invalidDimensionsOrUnrealizableTuningDoNotScheduleCurves() {
    verifyInvalidDimensions(new DoubleEvaluator());
    verifyInvalidDimensions(new BigDecimalEvaluator(MathContext.DECIMAL128));
  }

  private static <T> void verifyInvalidDimensions(ValueEvaluator<T> evaluator) {
    try (var kernel = new DefaultKernel(Executors.newVirtualThreadPerTaskExecutor())) {
      var orchestrator = VentedParallelCalculationsOrchestratorFactory.create(kernel, evaluator);
      var signal = supplied(new Signal(supplied(Voltage.volts("2.83"))));
      for (var value : List.of("0", "-1")) {
        assertEmpty(orchestrator.calculate(design(signal, List.of(),
            defaultEnclosure().withNetVolume(supplied(Volume.litres(value))), referenceDriver())));
        assertEmpty(orchestrator.calculate(design(signal, List.of(),
            defaultEnclosure().withTuning(supplied(Frequency.hertz(value))), referenceDriver())));
        assertEmpty(orchestrator.calculate(design(signal, List.of(),
            defaultEnclosure().withPort(defaultEnclosure().port().withGeometry(
                new CircularPortGeometry(supplied(Length.millimetres(value))))), referenceDriver())));
        assertEmpty(orchestrator.calculate(design(signal, List.of(),
            defaultEnclosure().withPort(defaultEnclosure().port().withLength(
                supplied(Length.millimetres(value)))), referenceDriver())));
      }
      // Even though the target tuning is positive, it demands a negative physical port length.
      var unrealizable = defaultEnclosure()
          .withNetVolume(supplied(Volume.litres("60")))
          .withTuning(supplied(Frequency.hertz("180")));
      assertEmpty(orchestrator.calculate(design(signal, List.of(), unrealizable, referenceDriver())));
    }
  }

  @Test
  void qtsAtOrAboveQesWithoutQmsDoesNotScheduleCurves() {
    verifyQtsQes(new DoubleEvaluator());
    verifyQtsQes(new BigDecimalEvaluator(MathContext.DECIMAL128));
  }

  private static <T> void verifyQtsQes(ValueEvaluator<T> evaluator) {
    try (var kernel = new DefaultKernel(Executors.newVirtualThreadPerTaskExecutor())) {
      var orchestrator = VentedParallelCalculationsOrchestratorFactory.create(kernel, evaluator);
      var signal = supplied(new Signal(supplied(Voltage.volts("2.83"))));
      var source = TestDrivers.eighteenSound10NW650Supplied();
      for (var qts : List.of("0.4", "0.5")) {
        var parameters = source.parameters().withQms(missing())
            .withQes(supplied(QFactor.of("0.4")))
            .withQts(supplied(QFactor.of(qts)));
        var invalid = new LoudspeakerDriver(source.manufacturer(), source.model(), source.active(),
            source.nominalDiameter(), source.nominalImpedance(), parameters,
            source.limits(), source.characteristics());
        assertEmpty(orchestrator.calculate(design(signal, List.of(), defaultEnclosure(), invalid)));
      }
    }
  }

  @Test
  void disabledFilterDoesNotAffectCalculatedFrequencyResponse() {
    verifyDisabledFilter(new DoubleEvaluator());
    verifyDisabledFilter(new BigDecimalEvaluator(MathContext.DECIMAL128));
  }

  private static <T> void verifyDisabledFilter(ValueEvaluator<T> evaluator) {
    try (var kernel = new DefaultKernel(Executors.newVirtualThreadPerTaskExecutor())) {
      var orchestrator = VentedParallelCalculationsOrchestratorFactory.create(kernel, evaluator);
      var signal = supplied(new Signal(supplied(Voltage.volts("2.83"))));
      var inactive = new FilterEntry(FilterId.create(),
          new ButterworthFilter(FilterPass.HIGH, FilterOrder.of(4), Frequency.hertz("100")), false);
      var plain = orchestrator.calculate(design(signal, List.of(), defaultEnclosure(), referenceDriver()));
      var filtered = orchestrator.calculate(design(signal, List.of(inactive), defaultEnclosure(), referenceDriver()));
      assertEquals(plain.frequencyResponse().stage().toCompletableFuture().join().response(),
          filtered.frequencyResponse().stage().toCompletableFuture().join().response());
    }
  }

  private static void assertEmpty(DesignCalculation calculation) {
    assertNull(calculation.frequencyResponse());
    assertNull(calculation.groupDelay());
    assertNull(calculation.impedance());
    assertNull(calculation.current());
    assertNull(calculation.power());
    assertNull(calculation.excursion());
    assertNull(calculation.spl());
    assertNull(calculation.portVelocity());
  }

  private static org.enclosurefx.domain.driver.Driver referenceDriver() {
    return TestDrivers.eighteenSound10NW650Supplied();
  }

  private static VentedEnclosure defaultEnclosure() {
    var losses = new EnclosureLosses(supplied(QFactor.of("70")), supplied(QFactor.of("7")));
    var port = new Port(new CircularPortGeometry(supplied(Length.millimetres("100"))),
        supplied(Length.millimetres("150")), new FreeTermination(), new FlushTermination());
    return new VentedEnclosure(supplied(Volume.litres("30")), losses,
        supplied(Frequency.hertz("60")), port, supplied(QFactor.of("60")));
  }

  private static LoudspeakerDesign design(ParameterValue<Signal> signal, List<FilterEntry> filters,
      VentedEnclosure enclosure, org.enclosurefx.domain.driver.Driver driver) {
    return new LoudspeakerDesign(LoudspeakerDesignId.create(),
        new Loudspeaker("Input validation fixture", enclosure,
            new DriverSelection(DriverId.create(), driver), DriverConfigurations.single()),
        signal, filters);
  }
}
