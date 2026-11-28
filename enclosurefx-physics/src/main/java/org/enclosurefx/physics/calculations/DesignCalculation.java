package org.enclosurefx.physics.calculations;

import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Power;
import org.enclosurefx.kernel.Execution;
import org.enclosurefx.physics.CurrentResult;
import org.enclosurefx.physics.ExcursionResult;
import org.enclosurefx.physics.FrequencyResponseResult;
import org.enclosurefx.physics.GroupDelayResult;
import org.enclosurefx.physics.ImpedanceResult;
import org.enclosurefx.physics.PortVelocityResult;
import org.enclosurefx.physics.PowerResult;
import org.enclosurefx.physics.SplResult;
import org.jspecify.annotations.Nullable;

public record DesignCalculation(@Nullable Execution<FrequencyResponseResult> frequencyResponse,
                                @Nullable Execution<ImpedanceResult> impedance, @Nullable Execution<CurrentResult> current,
                                @Nullable Execution<PowerResult> power, @Nullable Execution<ExcursionResult> excursion,
                                @Nullable Execution<SplResult> spl, @Nullable Execution<GroupDelayResult> groupDelay,
                                @Nullable Execution<PortVelocityResult> portVelocity,
                                @Nullable Length xmax,
                                @Nullable Power aesPower,
                                @Nullable Power programPower) {

  public static DesignCalculation empty() {
    return new DesignCalculation(null, null, null, null, null, null, null, null, null, null, null);
  }

  public void cancel() {
    if (frequencyResponse != null) {
      frequencyResponse.cancel();
    }
    if (impedance != null) {
      impedance.cancel();
    }
    if (current != null) {
      current.cancel();
    }
    if (power != null) {
      power.cancel();
    }
    if (excursion != null) {
      excursion.cancel();
    }
    if (spl != null) {
      spl.cancel();
    }
    if (groupDelay != null) {
      groupDelay.cancel();
    }
    if (portVelocity != null) {
      portVelocity.cancel();
    }
  }
}
