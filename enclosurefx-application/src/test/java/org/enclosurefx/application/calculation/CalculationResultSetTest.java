package org.enclosurefx.application.calculation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Power;
import org.enclosurefx.kernel.Execution;
import org.enclosurefx.physics.CalculatedDesign;
import org.enclosurefx.physics.calculations.DesignCalculation;
import org.junit.jupiter.api.Test;

class CalculationResultSetTest {

  @Test
  void newGenerationCannotExposeOldCalculatedCurvesOrLimits() {
    var id = LoudspeakerDesignId.create();
    var old = CalculationResultSet.begin(List.of(new CalculationResultSet.DesignRef(id, "speaker")));
    var result = new org.enclosurefx.physics.PortVelocityResult(null, null);
    old = old.withCalculation(0, calculation(execution(), length(), power(), power()));
    old = old.completed(0, CalculationResultSet.Output.PORT_VELOCITY,
        current -> current.withPortVelocityResult(result));

    assertEquals(CalculationResultSet.Status.VALID,
        old.status(0, CalculationResultSet.Output.PORT_VELOCITY));
    assertEquals(result, old.results().getFirst().calculatedDesign().portVelocityResult());
    assertEquals(length(), old.results().getFirst().calculatedDesign().xmax());

    var current = CalculationResultSet.begin(List.of(new CalculationResultSet.DesignRef(id, "speaker")));
    assertEquals(CalculationResultSet.Status.PENDING,
        current.status(0, CalculationResultSet.Output.PORT_VELOCITY));
    assertEquals(CalculatedDesign.empty(), current.results().getFirst().calculatedDesign());

    current = current.withCalculation(0, calculation(null, null, null, null));
    assertEquals(CalculationResultSet.Status.UNAVAILABLE,
        current.status(0, CalculationResultSet.Output.PORT_VELOCITY));
    assertEquals(CalculationResultSet.Status.UNAVAILABLE,
        current.status(0, CalculationResultSet.Output.XMAX));
    assertNull(current.results().getFirst().calculatedDesign().portVelocityResult());
    assertNull(current.results().getFirst().calculatedDesign().xmax());
    assertNull(current.results().getFirst().calculatedDesign().aesPower());
    assertNull(current.results().getFirst().calculatedDesign().programPower());
  }

  @Test
  void missingExecutionsCannotPublishAnOldResult() {
    var state = CalculationResultSet.begin(List.of(
        new CalculationResultSet.DesignRef(LoudspeakerDesignId.create(), "speaker")))
        .withCalculation(0, DesignCalculation.empty());

    for (var output : CalculationResultSet.Output.values()) {
      assertEquals(CalculationResultSet.Status.UNAVAILABLE, state.status(0, output));
    }
    assertEquals(CalculatedDesign.empty(), state.results().getFirst().calculatedDesign());
    assertThrows(IllegalStateException.class, () ->
        state.completed(0, CalculationResultSet.Output.PORT_VELOCITY, value -> value));
  }

  @Test
  void independentlyCompletedOutputsNeverRestoreUnavailableValues() {
    var state = CalculationResultSet.begin(List.of(
        new CalculationResultSet.DesignRef(LoudspeakerDesignId.create(), "speaker")))
        .withCalculation(0, calculation(execution(), null, power(), null));

    state = state.completed(0, CalculationResultSet.Output.PORT_VELOCITY,
        value -> value.withPortVelocityResult(new org.enclosurefx.physics.PortVelocityResult(null, null)));
    assertEquals(CalculationResultSet.Status.VALID, state.status(0, CalculationResultSet.Output.PORT_VELOCITY));
    assertEquals(CalculationResultSet.Status.UNAVAILABLE, state.status(0, CalculationResultSet.Output.XMAX));
    assertNull(state.results().getFirst().calculatedDesign().xmax());
    assertEquals(power(), state.results().getFirst().calculatedDesign().aesPower());
    assertNull(state.results().getFirst().calculatedDesign().programPower());
  }

  @Test
  void generationHasIndependentResultsForEachDesign() {
    var first = LoudspeakerDesignId.create();
    var second = LoudspeakerDesignId.create();
    var state = CalculationResultSet.begin(List.of(
        new CalculationResultSet.DesignRef(first, "one"),
        new CalculationResultSet.DesignRef(second, "two")));
    state = state.withCalculation(0, calculation(null, length(), null, null));
    state = state.withCalculation(1, DesignCalculation.empty());
    assertEquals(first, state.results().get(0).designId());
    assertEquals(second, state.results().get(1).designId());
    assertEquals(CalculationResultSet.Status.VALID, state.status(0, CalculationResultSet.Output.XMAX));
    assertEquals(CalculationResultSet.Status.UNAVAILABLE, state.status(1, CalculationResultSet.Output.XMAX));
  }

  @Test
  void failedSetupOnlyMarksThatDesignFailedAndLeavesLaterDesignAvailable() {
    var state = CalculationResultSet.begin(List.of(
        new CalculationResultSet.DesignRef(LoudspeakerDesignId.create(), "first"),
        new CalculationResultSet.DesignRef(LoudspeakerDesignId.create(), "second")));

    state = state.failedDesign(0);
    state = state.withCalculation(1, calculation(execution(), length(), null, null));
    state = state.completed(1, CalculationResultSet.Output.PORT_VELOCITY,
        current -> current.withPortVelocityResult(
            new org.enclosurefx.physics.PortVelocityResult(null, null)));

    assertEquals(CalculationResultSet.Status.FAILED,
        state.status(0, CalculationResultSet.Output.PORT_VELOCITY));
    assertEquals(CalculationResultSet.Status.VALID,
        state.status(1, CalculationResultSet.Output.PORT_VELOCITY));
    assertEquals(CalculationResultSet.Status.VALID,
        state.status(1, CalculationResultSet.Output.XMAX));
    assertEquals(CalculatedDesign.empty(), state.results().getFirst().calculatedDesign());
  }

  @Test
  void asynchronousFailureCannotBecomeValidOrRetainPreviousCurve() {
    var state = CalculationResultSet.begin(List.of(
        new CalculationResultSet.DesignRef(LoudspeakerDesignId.create(), "speaker")))
        .withCalculation(0, calculation(execution(), null, null, null));

    state = state.failed(0, CalculationResultSet.Output.PORT_VELOCITY);
    assertEquals(CalculationResultSet.Status.FAILED,
        state.status(0, CalculationResultSet.Output.PORT_VELOCITY));
    assertNull(state.results().getFirst().calculatedDesign().portVelocityResult());

    var failed = state;
    assertThrows(IllegalStateException.class, () ->
        failed.completed(0, CalculationResultSet.Output.PORT_VELOCITY, value -> value));
  }

  private static DesignCalculation calculation(
      Execution<org.enclosurefx.physics.PortVelocityResult> velocity,
      Length xmax, Power aes, Power program) {
    return new DesignCalculation(
        null, null, null, null, null, null, null, velocity,
        xmax, aes, program);
  }

  private static Length length() {
    return Length.millimetres("5");
  }

  private static Power power() {
    return Power.watts("100");
  }

  private static <T> Execution<T> execution() {
    var stage = new CompletableFuture<T>();
    return new Execution<>() {
      @Override public java.util.concurrent.CompletionStage<T> stage() { return stage; }
      @Override public boolean cancel() { return stage.cancel(false); }
      @Override public boolean isCancelled() { return stage.isCancelled(); }
      @Override public boolean isDone() { return stage.isDone(); }
    };
  }
}
