package org.enclosurefx.physics.vented.calculations;

import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.filter.FilterEntry;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.port.PortGeometryAreaCalculator;
import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.domain.port.RectangularPortGeometry;
import org.enclosurefx.physics.formulas.AcousticConstants;
import org.enclosurefx.kernel.Kernel;
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.FrequencySweeps;
import org.enclosurefx.physics.calculations.CalculationInputs;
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
    if (!CalculationInputs.positive(volume.orElseThrow().cubicMetres())
        || !CalculationInputs.positive(tuning.orElseThrow().hertz())
        || !CalculationInputs.positive(portArea.orElseThrow().squareMetres())) {
      return DesignCalculation.empty();
    }
    var geometry = enclosure.port().geometry();
    if (geometry instanceof CircularPortGeometry circular
        && (circular.diameter().optional().isEmpty()
            || !CalculationInputs.positive(circular.diameter().value().metres()))) {
      return DesignCalculation.empty();
    }
    if (geometry instanceof RectangularPortGeometry rectangular
        && (rectangular.width().optional().isEmpty() || rectangular.height().optional().isEmpty()
            || !CalculationInputs.positive(rectangular.width().value().metres())
            || !CalculationInputs.positive(rectangular.height().value().metres()))) {
      return DesignCalculation.empty();
    }
    if (enclosure.port().length().optional().isPresent()
        && !CalculationInputs.positive(enclosure.port().length().value().metres())) {
      return DesignCalculation.empty();
    }
    if (enclosure.tuning() instanceof org.enclosurefx.domain.parameter.SuppliedValue<?>) {
      var physicalLength = new PortCalculator().requiredPhysicalLength(
          enclosure.port(), volume.orElseThrow(), tuning.orElseThrow(), AcousticConstants.SPEED_OF_SOUND);
      if (physicalLength.isEmpty()
          || !CalculationInputs.positive(physicalLength.orElseThrow().metres())) {
        return DesignCalculation.empty();
      }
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
    var current = voltage.map(
        supplied -> kernel.submit(context -> ventedCurrentCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);
    var power = voltage.map(
        supplied -> kernel.submit(context -> ventedPowerCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);
    var excursion = voltage.map(
        supplied -> kernel.submit(context -> ventedExcursionCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);
    var spl = voltage.filter(supplied -> !CalculationInputs.isZero(supplied))
        .map(
            supplied -> kernel.submit(context -> ventedSplCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);
    var portVelocity = voltage.map(
        supplied -> kernel.submit(context -> ventedPortVelocityCalculator.calculate(effective, supplied, filters, FrequencySweeps.AUDIO)))
        .orElse(null);

    return new DesignCalculation(response, impedance, current, power, excursion, spl, groupDelay, portVelocity,
        driver.limits().xmax().value(), driver.limits().aesPower().value(), driver.limits().programPower().value());
  }
}
