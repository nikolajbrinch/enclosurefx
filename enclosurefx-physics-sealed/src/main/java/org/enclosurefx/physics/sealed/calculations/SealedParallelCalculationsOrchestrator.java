package org.enclosurefx.physics.sealed.calculations;

import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.domain.filter.FilterEntry;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.kernel.Kernel;
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.FrequencySweeps;
import org.enclosurefx.physics.calculations.CalculationInputs;
import org.enclosurefx.physics.calculations.ThieleSmallQValidation;
import org.enclosurefx.physics.calculations.CalculationsOrchestrator;
import org.enclosurefx.physics.calculations.DesignCalculation;
import org.enclosurefx.physics.calculations.EffectiveDriverResolver;

public final class SealedParallelCalculationsOrchestrator<T> implements CalculationsOrchestrator<T> {

  private final Kernel kernel;

  private final EffectiveDriverResolver configuredDriverResolver;

  private final EffectiveSealedEnclosureValuesResolver<T> sealedValuesResolver;
  private final SealedFrequencyResponseCalculator<T> sealedFrequencyResponseCalculator;
  private final SealedImpedanceCalculator<T> sealedImpedanceCalculator;
  private final SealedCurrentCalculator<T> sealedCurrentCalculator;
  private final SealedPowerCalculator<T> sealedPowerCalculator;
  private final SealedExcursionCalculator<T> sealedExcursionCalculator;
  private final SealedSplCalculator<T> sealedSplCalculator;
  private final SealedGroupDelayCalculator<T> sealedGroupDelayCalculator;

  public SealedParallelCalculationsOrchestrator(Kernel kernel, EffectiveDriverResolver configuredDriverResolver,
      EffectiveSealedEnclosureValuesResolver<T> sealedValuesResolver,
      SealedFrequencyResponseCalculator<T> sealedFrequencyResponseCalculator, SealedImpedanceCalculator<T> sealedImpedanceCalculator,
      SealedCurrentCalculator<T> sealedCurrentCalculator, SealedPowerCalculator<T> sealedPowerCalculator,
      SealedExcursionCalculator<T> sealedExcursionCalculator, SealedSplCalculator<T> sealedSplCalculator,
      SealedGroupDelayCalculator<T> sealedGroupDelayCalculator

  ) {
    this.kernel = kernel;
    this.configuredDriverResolver = configuredDriverResolver;
    this.sealedValuesResolver = sealedValuesResolver;
    this.sealedFrequencyResponseCalculator = sealedFrequencyResponseCalculator;
    this.sealedImpedanceCalculator = sealedImpedanceCalculator;
    this.sealedCurrentCalculator = sealedCurrentCalculator;
    this.sealedPowerCalculator = sealedPowerCalculator;
    this.sealedExcursionCalculator = sealedExcursionCalculator;
    this.sealedSplCalculator = sealedSplCalculator;
    this.sealedGroupDelayCalculator = sealedGroupDelayCalculator;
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

    if (loudspeaker.enclosure() instanceof SealedEnclosure sealed) {
      return calculateSealed(design, driver, sealed);
    }

    throw new IllegalStateException("Unsupported enclosure type: " + loudspeaker.enclosure().getClass().getName());
  }

  private DesignCalculation calculateSealed(LoudspeakerDesign design, EffectiveDriver driver, SealedEnclosure enclosure) {
    // An incomplete combined-Q model cannot be silently treated as lossless.
    if (enclosure.losses().mode() == org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED
        && enclosure.losses().qb().optional().isEmpty()) {
      return DesignCalculation.empty();
    }

    var volume = enclosure.netVolume().optional();

    if (volume.isEmpty()) {
      return DesignCalculation.empty();
    }

    var values = sealedValuesResolver.resolve(driver.parameters(), volume.orElseThrow(), enclosure.losses().effectiveQa(), enclosure.losses().effectiveQl());

    if (values.isEmpty()) {
      return DesignCalculation.empty();
    }

    var xmax = driver.limits().xmax();

    var filters = design.filters().stream().filter(FilterEntry::enabled).map(FilterEntry::filter).toList();

    var effective = values.orElseThrow();
    var voltage = CalculationInputs.voltage(design);
    var response = kernel.submit(context -> sealedFrequencyResponseCalculator.calculate(effective, filters, FrequencySweeps.AUDIO));
    var groupDelay = kernel.submit(context -> sealedGroupDelayCalculator.calculate(effective, filters, FrequencySweeps.AUDIO));
    var impedance = kernel.submit(context -> sealedImpedanceCalculator.calculate(effective, FrequencySweeps.AUDIO));
    var current = voltage.<org.enclosurefx.kernel.Execution<org.enclosurefx.physics.CurrentResult>>map(
        supplied -> kernel.submit(context -> sealedCurrentCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);
    var power = voltage.<org.enclosurefx.kernel.Execution<org.enclosurefx.physics.PowerResult>>map(
        supplied -> kernel.submit(context -> sealedPowerCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);
    var excursion = voltage.<org.enclosurefx.kernel.Execution<org.enclosurefx.physics.ExcursionResult>>map(
        supplied -> kernel.submit(context -> sealedExcursionCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);
    var spl = voltage.filter(supplied -> !CalculationInputs.isZero(supplied))
        .<org.enclosurefx.kernel.Execution<org.enclosurefx.physics.SplResult>>map(
            supplied -> kernel.submit(context -> sealedSplCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);
    return new DesignCalculation(
        response,
        impedance,
        current,
        power,
        excursion,
        spl,
        groupDelay,
        null,
        xmax.value(), driver.limits().aesPower().value(), driver.limits().programPower().value());
  }
}
