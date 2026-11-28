package org.enclosurefx.physics.vented.calculations;

import org.enclosurefx.domain.port.PortGeometryAreaCalculator;
import org.enclosurefx.kernel.Kernel;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.calculations.DriverCharacteristicsResolver;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.calculations.EffectiveDriverResolver;
import org.enclosurefx.physics.calculations.FilterChainTransferFunctionCalculator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;

public final class VentedParallelCalculationsOrchestratorFactory {

  private VentedParallelCalculationsOrchestratorFactory() {
  }

  public static <T> VentedParallelCalculationsOrchestrator<T> create(Kernel kernel, ValueEvaluator<T> evaluator) {
    var driverCharacteristicsResolver = new DriverCharacteristicsResolver();
    var effectiveDriverResolver = new EffectiveDriverResolver(driverCharacteristicsResolver);
    var thieleSmallResolver = new ThieleSmallResolver();
    var sweepCalculator = new FrequencySweepCalculator<T>(evaluator);
    var filterChainTransferFunctionCalculator = new FilterChainTransferFunctionCalculator<T>(evaluator);
    var driverExcitationCalculator = new DriverExcitationCalculator<T>(filterChainTransferFunctionCalculator, evaluator);
    var ventedValuesResolver = new EffectiveVentedEnclosureValuesResolver<T>(thieleSmallResolver, evaluator);
    var ventedSmallSignalCalculator = new VentedDriverSmallSignalCalculator<T>(evaluator);
    var ventedPhysicalTransferFunctionCalculator = new VentedPhysicalTransferFunctionCalculator<>(
        ventedSmallSignalCalculator, sweepCalculator, evaluator);
    var ventedSystemTransferFunctionCalculator = new VentedSystemTransferFunctionCalculator<>(ventedPhysicalTransferFunctionCalculator,
        filterChainTransferFunctionCalculator, evaluator);
    var ventedFrequencyResponseCalculator = new VentedFrequencyResponseCalculator<T>(ventedSystemTransferFunctionCalculator, evaluator);
    var ventedImpedanceCalculator = new VentedImpedanceCalculator<T>(ventedSmallSignalCalculator, sweepCalculator, evaluator);
    var ventedCurrentCalculator = new VentedCurrentCalculator<T>(ventedSmallSignalCalculator, driverExcitationCalculator, sweepCalculator, evaluator);
    var ventedPowerCalculator = new VentedPowerCalculator<T>(ventedSmallSignalCalculator, driverExcitationCalculator, sweepCalculator, evaluator);
    var ventedExcursionCalculator = new VentedExcursionCalculator<T>(ventedSmallSignalCalculator, driverExcitationCalculator,
        sweepCalculator, evaluator);
    var ventedAcousticPressureCalculator = new VentedAcousticPressureCalculator<T>(ventedSmallSignalCalculator, evaluator);
    var ventedSplCalculator = new VentedSplCalculator<T>(ventedAcousticPressureCalculator,
        ventedFrequencyResponseCalculator, sweepCalculator, driverExcitationCalculator, evaluator);
    var ventedGroupDelayCalculator = new VentedGroupDelayCalculator<T>(ventedSystemTransferFunctionCalculator, evaluator);
    var ventedPortVelocityCalculator = new VentedPortVelocityCalculator<T>(ventedSmallSignalCalculator, driverExcitationCalculator,
        sweepCalculator, evaluator);
    var portGeometryAreaCalculator = new PortGeometryAreaCalculator();

    return new VentedParallelCalculationsOrchestrator<T>(kernel, effectiveDriverResolver, ventedValuesResolver,
        ventedFrequencyResponseCalculator, ventedImpedanceCalculator,
        ventedCurrentCalculator, ventedPowerCalculator,
        ventedExcursionCalculator, ventedSplCalculator,
        ventedGroupDelayCalculator, ventedPortVelocityCalculator, portGeometryAreaCalculator);
  }
}
