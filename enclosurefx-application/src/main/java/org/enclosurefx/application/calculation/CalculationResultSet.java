package org.enclosurefx.application.calculation;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.UnaryOperator;

import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.physics.CalculatedDesign;
import org.enclosurefx.physics.CalculatedDesignResult;
import org.enclosurefx.physics.calculations.DesignCalculation;

/**
 * Immutable state of one calculation generation for the graphed designs.
 *
 * A new generation has no valid data from an earlier design configuration.
 * The UI must only render {@link #results()}, never retain results from a
 * previous generation as if they were current.
 *
 * Each output is tracked independently: missing calculations and missing
 * driver limits are UNAVAILABLE, not previous successful values. This class
 * is JavaFX-independent and all mutations are explicit state transitions.
 */
public final class CalculationResultSet {

  public enum Output {
    RESPONSE, IMPEDANCE, CURRENT, POWER, EXCURSION, SPL, GROUP_DELAY,
    PORT_VELOCITY, XMAX, AES_POWER, PROGRAM_POWER
  }

  public enum Status {
    PENDING, VALID, UNAVAILABLE, FAILED
  }

  public record DesignRef(LoudspeakerDesignId id, String name) {
    public DesignRef {
      Objects.requireNonNull(id);
      Objects.requireNonNull(name);
    }
  }

  private record Entry(
      LoudspeakerDesignId id,
      String name,
      CalculatedDesign value,
      Map<Output, Status> statuses) {
  }

  private final List<Entry> entries;

  private CalculationResultSet(List<Entry> entries) {
    this.entries = List.copyOf(entries);
  }

  public static CalculationResultSet begin(List<DesignRef> designs) {
    Objects.requireNonNull(designs);
    var entries = new ArrayList<Entry>(designs.size());
    for (var design : designs) {
      var statuses = new EnumMap<Output, Status>(Output.class);
      for (var output : Output.values()) {
        statuses.put(output, Status.PENDING);
      }
      entries.add(new Entry(
          design.id(), design.name(), CalculatedDesign.empty(), Map.copyOf(statuses)));
    }
    return new CalculationResultSet(entries);
  }

  /**
   * Register the outputs offered by this calculation. Every null execution
   * or driver limit is explicitly unavailable, even when a previous run had
   * that value. Executions stay pending until completed by the caller.
   */
  public CalculationResultSet withCalculation(int index, DesignCalculation calculation) {
    Objects.requireNonNull(calculation);

    var previous = entries.get(index);
    var statuses = new EnumMap<Output, Status>(Output.class);
    statuses.put(Output.RESPONSE, statusOf(calculation.frequencyResponse()));
    statuses.put(Output.IMPEDANCE, statusOf(calculation.impedance()));
    statuses.put(Output.CURRENT, statusOf(calculation.current()));
    statuses.put(Output.POWER, statusOf(calculation.power()));
    statuses.put(Output.EXCURSION, statusOf(calculation.excursion()));
    statuses.put(Output.SPL, statusOf(calculation.spl()));
    statuses.put(Output.GROUP_DELAY, statusOf(calculation.groupDelay()));
    statuses.put(Output.PORT_VELOCITY, statusOf(calculation.portVelocity()));
    statuses.put(Output.XMAX, valueStatus(calculation.xmax()));
    statuses.put(Output.AES_POWER, valueStatus(calculation.aesPower()));
    statuses.put(Output.PROGRAM_POWER, valueStatus(calculation.programPower()));

    // Begin with an empty result; only synchronous limits from *this*
    // calculation may be added before asynchronous executions complete.
    var value = CalculatedDesign.empty()
        .withXmax(calculation.xmax())
        .withAesPower(calculation.aesPower())
        .withProgramPower(calculation.programPower());

    return replace(index, new Entry(
        previous.id(), previous.name(), value, Map.copyOf(statuses)));
  }

  /**
   * Publish one completed output for the current generation. The caller must
   * check its generation token before calling this method.
   */
  public CalculationResultSet completed(
      int index, Output output, UnaryOperator<CalculatedDesign> update) {
    Objects.requireNonNull(output);
    Objects.requireNonNull(update);
    var current = entries.get(index);
    if (current.statuses().get(output) != Status.PENDING) {
      throw new IllegalStateException("Output is not pending: " + output);
    }

    var statuses = new EnumMap<>(current.statuses());
    statuses.put(output, Status.VALID);
    return replace(index, new Entry(
        current.id(), current.name(), Objects.requireNonNull(update.apply(current.value())),
        Map.copyOf(statuses)));
  }

  /**
   * Mark a pending output failed without publishing any result. Unavailable
   * outputs remain unavailable; a completed output remains valid.
   */
  public CalculationResultSet failed(int index, Output output) {
    Objects.requireNonNull(output);
    var entry = entries.get(index);
    if (entry.statuses().get(output) != Status.PENDING) {
      return this;
    }
    var statuses = new EnumMap<>(entry.statuses());
    statuses.put(output, Status.FAILED);
    return replace(index, new Entry(
        entry.id(), entry.name(), entry.value(), Map.copyOf(statuses)));
  }

  /**
   * A synchronous calculator failure prevents all pending output executions
   * from being submitted. Keep previously unavailable outputs unchanged.
   */
  public CalculationResultSet failedDesign(int index) {
    var entry = entries.get(index);
    var statuses = new EnumMap<>(entry.statuses());
    for (var output : Output.values()) {
      if (statuses.get(output) == Status.PENDING) {
        statuses.put(output, Status.FAILED);
      }
    }
    return replace(index, new Entry(
        entry.id(), entry.name(), entry.value(), Map.copyOf(statuses)));
  }

  /** Whether at least one graphed design failed to calculate this output. */
  public boolean hasFailure(Output output) {
    Objects.requireNonNull(output);
    return entries.stream().anyMatch(entry -> entry.statuses().get(output) == Status.FAILED);
  }

  public Status status(int index, Output output) {
    return entries.get(index).statuses().get(Objects.requireNonNull(output));
  }

  public List<CalculatedDesignResult> results() {
    return entries.stream()
        .map(entry -> new CalculatedDesignResult(entry.id(), entry.name(), entry.value()))
        .toList();
  }

  private CalculationResultSet replace(int index, Entry replacement) {
    var copy = new ArrayList<>(entries);
    copy.set(index, replacement);
    return new CalculationResultSet(copy);
  }

  private static Status statusOf(Object execution) {
    return execution == null ? Status.UNAVAILABLE : Status.PENDING;
  }

  private static Status valueStatus(Object value) {
    return value == null ? Status.UNAVAILABLE : Status.VALID;
  }
}
