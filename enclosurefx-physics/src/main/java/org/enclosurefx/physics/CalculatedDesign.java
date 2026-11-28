package org.enclosurefx.physics;

import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Power;
import org.jspecify.annotations.Nullable;

public record CalculatedDesign(
    @Nullable FrequencyResponseResult frequencyResponseResult,
    @Nullable ImpedanceResult impedanceResult,
    @Nullable CurrentResult currentResult,
    @Nullable PowerResult powerResult,
    @Nullable ExcursionResult excursionResult,
    @Nullable SplResult splResult,
    @Nullable GroupDelayResult groupDelayResult,
    @Nullable PortVelocityResult portVelocityResult,
    @Nullable Length xmax,
    @Nullable Power aesPower,
    @Nullable Power programPower
) {

  public static CalculatedDesign empty() {
    return new CalculatedDesign(
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null
    );
  }

  public CalculatedDesign withFrequencyResult(
      FrequencyResponseResult result
  ) {
    return new CalculatedDesign(
        result,
        impedanceResult,
        currentResult,
        powerResult,
        excursionResult,
        splResult,
        groupDelayResult,
        portVelocityResult,
        xmax,
        aesPower,
        programPower
    );
  }

  public CalculatedDesign withImpedanceResult(
      ImpedanceResult result
  ) {
    return new CalculatedDesign(
        frequencyResponseResult,
        result,
        currentResult,
        powerResult,
        excursionResult,
        splResult,
        groupDelayResult,
        portVelocityResult,
        xmax,
        aesPower,
        programPower
    );
  }

  public CalculatedDesign withCurrentResult(
      CurrentResult result
  ) {
    return new CalculatedDesign(
        frequencyResponseResult,
        impedanceResult,
        result,
        powerResult,
        excursionResult,
        splResult,
        groupDelayResult,
        portVelocityResult,
        xmax,
        aesPower,
        programPower
    );
  }

  public CalculatedDesign withPowerResult(
      PowerResult result
  ) {
    return new CalculatedDesign(
        frequencyResponseResult,
        impedanceResult,
        currentResult,
        result,
        excursionResult,
        splResult,
        groupDelayResult,
        portVelocityResult,
        xmax,
        aesPower,
        programPower
    );
  }

  public CalculatedDesign withExcursionResult(
      ExcursionResult result
  ) {
    return new CalculatedDesign(
        frequencyResponseResult,
        impedanceResult,
        currentResult,
        powerResult,
        result,
        splResult,
        groupDelayResult,
        portVelocityResult,
        xmax,
        aesPower,
        programPower
    );
  }

  public CalculatedDesign withSplResult(
      SplResult result
  ) {
    return new CalculatedDesign(
        frequencyResponseResult,
        impedanceResult,
        currentResult,
        powerResult,
        excursionResult,
        result,
        groupDelayResult,
        portVelocityResult,
        xmax,
        aesPower,
        programPower
    );
  }

  public CalculatedDesign withGroupDelayResult(
      GroupDelayResult result
  ) {
    return new CalculatedDesign(
        frequencyResponseResult,
        impedanceResult,
        currentResult,
        powerResult,
        excursionResult,
        splResult,
        result,
        portVelocityResult,
        xmax,
        aesPower,
        programPower
    );
  }

  public CalculatedDesign withPortVelocityResult(
      PortVelocityResult result
  ) {
    return new CalculatedDesign(
        frequencyResponseResult,
        impedanceResult,
        currentResult,
        powerResult,
        excursionResult,
        splResult,
        groupDelayResult,
        result,
        xmax,
        aesPower,
        programPower
    );
  }

  public CalculatedDesign withXmax(
      @Nullable Length xmax
  ) {
    return new CalculatedDesign(
        frequencyResponseResult,
        impedanceResult,
        currentResult,
        powerResult,
        excursionResult,
        splResult,
        groupDelayResult,
        portVelocityResult,
        xmax,
        aesPower,
        programPower
    );
  }

  public CalculatedDesign withAesPower(
      @Nullable Power aesPower
  ) {
    return new CalculatedDesign(
        frequencyResponseResult,
        impedanceResult,
        currentResult,
        powerResult,
        excursionResult,
        splResult,
        groupDelayResult,
        portVelocityResult,
        xmax,
        aesPower,
        programPower
    );
  }

  public CalculatedDesign withProgramPower(
      @Nullable Power programPower
  ) {
    return new CalculatedDesign(
        frequencyResponseResult,
        impedanceResult,
        currentResult,
        powerResult,
        excursionResult,
        splResult,
        groupDelayResult,
        portVelocityResult,
        xmax,
        aesPower,
        programPower
    );
  }
}
