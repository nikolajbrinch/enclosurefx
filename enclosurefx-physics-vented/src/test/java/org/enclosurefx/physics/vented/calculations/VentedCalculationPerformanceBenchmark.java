package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.MathContext;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.domain.loudspeaker.DriverSelection;
import org.enclosurefx.domain.loudspeaker.Loudspeaker;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.loudspeaker.SingleDriver;
import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.domain.signal.Signal;
import org.enclosurefx.kernel.DefaultKernel;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.physics.calculations.DesignCalculation;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Opt-in measurement of a complete vented design recalculation (all eight
 * curves, using the application's normal audio sweep and kernel scheduling).
 *
 * The Benchmark suffix intentionally excludes this class from Surefire's
 * standard *Test/*Tests patterns. Run explicitly with:
 * mvn -pl enclosurefx-physics-vented -am -Dtest=VentedCalculationPerformanceBenchmark
 *     -Dsurefire.failIfNoSpecifiedTests=false test
 *
 * Numbers are observations, not CI pass/fail latency limits. For precise
 * cross-machine comparisons use a dedicated JMH benchmark.
 */
@Tag("performance")
final class VentedCalculationPerformanceBenchmark {

  private static final int WARMUP_RUNS = 5;
  private static final int MEASURED_RUNS = 20;

  @Test
  void reportCompleteVentedCalculationLatencyForPreciseAndUltra() {
    var design = exampleDesign();
    measure("Precise (34)", design, MathContext.DECIMAL128);
    measure("Ultra (40)", design, new MathContext(40));
  }

  private static void measure(String precision, LoudspeakerDesign design, MathContext mathContext) {
    var evaluator = new BigDecimalEvaluator(mathContext);
    try (var kernel = DefaultKernel.create()) {
      var orchestrator = VentedParallelCalculationsOrchestratorFactory.create(kernel, evaluator);

      for (int i = 0; i < WARMUP_RUNS; i++) {
        runCompleteCalculation(orchestrator, design);
      }

      long[] durations = new long[MEASURED_RUNS];
      for (int i = 0; i < MEASURED_RUNS; i++) {
        long started = System.nanoTime();
        var result = orchestrator.calculate(design);
        awaitAll(result);
        durations[i] = System.nanoTime() - started;
        verifyEightCurves(result);
      }

      Arrays.sort(durations);
      double median = (durations[MEASURED_RUNS / 2 - 1] + durations[MEASURED_RUNS / 2]) / 2.0;
      int p95Index = (int) Math.ceil(0.95 * MEASURED_RUNS) - 1;

      System.out.printf(Locale.ROOT,
          "%s | complete vented recalculation, 8 curves | warmup=%d, runs=%d"
              + " | median=%.2f ms | p95=%.2f ms | max=%.2f ms"
              + " | processors=%d | JDK=%s%n",
          precision, WARMUP_RUNS, MEASURED_RUNS,
          median / 1_000_000.0, durations[p95Index] / 1_000_000.0,
          durations[MEASURED_RUNS - 1] / 1_000_000.0,
          Runtime.getRuntime().availableProcessors(), Runtime.version());
    }
  }

  private static void runCompleteCalculation(
      VentedParallelCalculationsOrchestrator<?> orchestrator, LoudspeakerDesign design) {
    var result = orchestrator.calculate(design);
    awaitAll(result);
    verifyEightCurves(result);
  }

  private static void awaitAll(DesignCalculation result) {
    CompletableFuture.allOf(
        result.frequencyResponse().stage().toCompletableFuture(),
        result.impedance().stage().toCompletableFuture(),
        result.current().stage().toCompletableFuture(),
        result.power().stage().toCompletableFuture(),
        result.excursion().stage().toCompletableFuture(),
        result.spl().stage().toCompletableFuture(),
        result.groupDelay().stage().toCompletableFuture(),
        result.portVelocity().stage().toCompletableFuture()).join();
  }

  private static void verifyEightCurves(DesignCalculation result) {
    int points = result.frequencyResponse().stage().toCompletableFuture().join()
        .response().points().size();
    // FrequencySweeps.AUDIO uses the production 5 Hz to 20 kHz sweep
    // with 24 points per octave. Count is evaluated rather than hardcoded.
    assertTrue(points > 200, "The complete audio sweep must contain many points");
    assertEquals(points, result.impedance().stage().toCompletableFuture().join().response().points().size());
    assertEquals(points, result.current().stage().toCompletableFuture().join().response().points().size());
    assertEquals(points, result.power().stage().toCompletableFuture().join().response().points().size());
    assertEquals(points, result.excursion().stage().toCompletableFuture().join().response().points().size());
    assertEquals(points, result.spl().stage().toCompletableFuture().join().response().points().size());
    assertEquals(points, result.groupDelay().stage().toCompletableFuture().join().response().points().size());
    assertEquals(points, result.portVelocity().stage().toCompletableFuture().join().response().points().size());
  }

  private static LoudspeakerDesign exampleDesign() {
    var port = Port.emptyCircular().withGeometry(
        new CircularPortGeometry(supplied(Length.millimetres("120"))));
    var enclosure = new VentedEnclosure(
        supplied(Volume.litres("30")),
        new EnclosureLosses(supplied(QFactor.of("70")), supplied(QFactor.of("7"))),
        supplied(Frequency.hertz("60")),
        port,
        supplied(QFactor.of("60")));

    var loudspeaker = new Loudspeaker(
        "10NW650 performance fixture", enclosure,
        new DriverSelection(DriverId.create(), TestDrivers.eighteenSound10NW650Supplied()),
        new SingleDriver());

    return new LoudspeakerDesign(
        LoudspeakerDesignId.create(),
        loudspeaker,
        supplied(new Signal(supplied(Voltage.volts("2.83")))),
        List.of());
  }
}
