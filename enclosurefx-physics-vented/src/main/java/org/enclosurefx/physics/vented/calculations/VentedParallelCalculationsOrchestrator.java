package org.enclosurefx.physics.vented.calculations;

import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.filter.FilterEntry;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.port.PortGeometryAreaCalculator;
import org.enclosurefx.kernel.Kernel;
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.FrequencySweeps;
import org.enclosurefx.physics.calculations.CalculationInputs;
import org.enclosurefx.physics.calculations.ThieleSmallQValidation;
import org.enclosurefx.physics.calculations.CalculationsOrchestrator;
import org.enclosurefx.physics.calculations.DesignCalculation;
import org.enclosurefx.physics.calculations.EffectiveDriverResolver;

public final class VentedParallelCalculationsOrchestrator<T> implements CalculationsOrchestrator<T> {

  private final Kernel kernel;

  private final EffectiveDriverResolver configuredDriverResolver;

  private final EffectiveVentedEnclosureValuesResolver<T> ventedValuesResolver;
  private final VentedFrequencyResponseCalculator<T> ventedFrequencyResponseCalculator;
  private final VentedImpedanceCalculator<T> ventedImpedanceCalculator;
  private final VentedCurrentCalculator<T> ventedCurrentCalculator;
  private final VentedPowerCalculator<T> ventedPowerCalculator;
  private final VentedExcursionCalculator<T> ventedExcursionCalculator;
  private final VentedSplCalculator<T> ventedSplCalculator;
  private final VentedGroupDelayCalculator<T> ventedGroupDelayCalculator;
  private final VentedPortVelocityCalculator<T> ventedPortVelocityCalculator;

  private final PortGeometryAreaCalculator portGeometryAreaCalculator;

  public VentedParallelCalculationsOrchestrator(Kernel kernel, EffectiveDriverResolver configuredDriverResolver,
      EffectiveVentedEnclosureValuesResolver<T> ventedValuesResolver,
      VentedFrequencyResponseCalculator<T> ventedFrequencyResponseCalculator, VentedImpedanceCalculator<T> ventedImpedanceCalculator,
      VentedCurrentCalculator<T> ventedCurrentCalculator, VentedPowerCalculator<T> ventedPowerCalculator,
      VentedExcursionCalculator<T> ventedExcursionCalculator, VentedSplCalculator<T> ventedSplCalculator,
      VentedGroupDelayCalculator<T> ventedGroupDelayCalculator, VentedPortVelocityCalculator<T> ventedPortVelocityCalculator,
      PortGeometryAreaCalculator portGeometryAreaCalculator) {
    this.kernel = kernel;
    this.configuredDriverResolver = configuredDriverResolver;
    this.ventedValuesResolver = ventedValuesResolver;
    this.ventedFrequencyResponseCalculator = ventedFrequencyResponseCalculator;
    this.ventedImpedanceCalculator = ventedImpedanceCalculator;
    this.ventedCurrentCalculator = ventedCurrentCalculator;
    this.ventedPowerCalculator = ventedPowerCalculator;
    this.ventedExcursionCalculator = ventedExcursionCalculator;
    this.ventedSplCalculator = ventedSplCalculator;
    this.ventedGroupDelayCalculator = ventedGroupDelayCalculator;
    this.ventedPortVelocityCalculator = ventedPortVelocityCalculator;
    this.portGeometryAreaCalculator = portGeometryAreaCalculator;
  }

  public DesignCalculation calculate(LoudspeakerDesign design) {
    var loudspeaker = design.loudspeaker();

    if (loudspeaker == null || loudspeaker.driver() == null) {
      return DesignCalculation.empty();
    }

    // Reject physically inconsistent Q inputs before either numerical backend evaluates them.
    if (ThieleSmallQValidation.cannotDeriveQes(loudspeaker.driver().driver().parameters())) {
      return DesignCalculation.empty();
    }

    var driver = configuredDriverResolver.resolve(loudspeaker.driver(), loudspeaker.driverConfiguration());

    if (loudspeaker.enclosure() instanceof VentedEnclosure vented) {
      return calculateVented(design, driver, vented);
    }

    throw new IllegalStateException("Unsupported enclosure type: " + loudspeaker.enclosure().getClass().getName());
  }

  private DesignCalculation calculateVented(LoudspeakerDesign design, EffectiveDriver driver, VentedEnclosure enclosure) {
    // An incomplete combined-Q model cannot be silently treated as lossless.
    if (enclosure.losses().mode() == org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED
        && enclosure.losses().qb().optional().isEmpty()) {
      return DesignCalculation.empty();
    }

    var volume = enclosure.netVolume().optional();
    var tuning = enclosure.tuning().optional();

    var portArea = portGeometryAreaCalculator.calculate(enclosure.port().geometry());

    if (volume.isEmpty() || tuning.isEmpty() || portArea.isEmpty()) {
      return DesignCalculation.empty();
    }

    var values = ventedValuesResolver.resolve(driver, volume.orElseThrow(), tuning.orElseThrow(), portArea.orElseThrow(),
        enclosure.losses().effectiveQa(), enclosure.losses().effectiveQl(), enclosure.effectiveQp());

    if (values.isEmpty()) {
      return DesignCalculation.empty();
    }

    var filters = design.filters().stream().filter(FilterEntry::enabled).map(FilterEntry::filter).toList();

    var effective = values.orElseThrow();
    var voltage = CalculationInputs.voltage(design);
    var response = kernel.submit(context -> ventedFrequencyResponseCalculator.calculate(effective, filters, FrequencySweeps.AUDIO));
    var groupDelay = kernel.submit(context -> ventedGroupDelayCalculator.calculate(effective, filters, FrequencySweeps.AUDIO));
    var impedance = kernel.submit(context -> ventedImpedanceCalculator.calculate(effective, FrequencySweeps.AUDIO));
    var current = voltage.<org.enclosurefx.kernel.Execution<org.enclosurefx.physics.CurrentResult>>map(
        supplied -> kernel.submit(context -> ventedCurrentCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);
    var power = voltage.<org.enclosurefx.kernel.Execution<org.enclosurefx.physics.PowerResult>>map(
        supplied -> kernel.submit(context -> ventedPowerCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);
    var excursion = voltage.<org.enclosurefx.kernel.Execution<org.enclosurefx.physics.ExcursionResult>>map(
        supplied -> kernel.submit(context -> ventedExcursionCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);
    var spl = voltage.filter(supplied -> !CalculationInputs.isZero(supplied))
        .<org.enclosurefx.kernel.Execution<org.enclosurefx.physics.SplResult>>map(
            supplied -> kernel.submit(context -> ventedSplCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);
    var portVelocity = voltage.<org.enclosurefx.kernel.Execution<org.enclosurefx.physics.PortVelocityResult>>map(
        supplied -> kernel.submit(context -> ventedPortVelocityCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);

    return new DesignCalculation(response, impedance, current, power, excursion, spl, groupDelay, portVelocity,
        driver.limits().xmax().value(), driver.limits().aesPower().value(), driver.limits().programPower().value());
  }
}
