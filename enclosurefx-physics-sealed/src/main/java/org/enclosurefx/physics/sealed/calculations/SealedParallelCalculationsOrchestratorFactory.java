package org.enclosurefx.physics.sealed.calculations;

import org.enclosurefx.kernel.Kernel;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.calculations.DriverCharacteristicsResolver;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.calculations.EffectiveDriverResolver;
import org.enclosurefx.physics.calculations.FilterChainTransferFunctionCalculator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;

public final class SealedParallelCalculationsOrchestratorFactory {

  private SealedParallelCalculationsOrchestratorFactory() {
  }

  public static <T> SealedParallelCalculationsOrchestrator<T> create(Kernel kernel, ValueEvaluator<T> evaluator) {
    var driverCharacteristicsResolver = new DriverCharacteristicsResolver();
    var effectiveDriverResolver = new EffectiveDriverResolver(driverCharacteristicsResolver);
    var thieleSmallResolver = new ThieleSmallResolver();
    var filterChainTransferFunctionCalculator = new FilterChainTransferFunctionCalculator<T>(evaluator);
    var driverExcitationCalculator = new DriverExcitationCalculator<T>(filterChainTransferFunctionCalculator, evaluator);
    var sweepCalculator = new FrequencySweepCalculator<T>(evaluator);
    var sealedValuesResolver = new EffectiveSealedEnclosureValuesResolver<T>(thieleSmallResolver, evaluator);
    var sealedSmallSignalCalculator = new SealedDriverSmallSignalCalculator<T>(evaluator);
    var sealedTransferFunctionCalculator = new SealedTransferFunctionCalculator<T>(sweepCalculator, evaluator);
    var sealedFrequencyResponseCalculator = new SealedFrequencyResponseCalculator<T>(sealedTransferFunctionCalculator, evaluator);
    var sealedImpedanceCalculator = new SealedImpedanceCalculator<T>(sealedSmallSignalCalculator, sweepCalculator, evaluator);
    var sealedCurrentCalculator = new SealedCurrentCalculator<T>(sealedSmallSignalCalculator, driverExcitationCalculator, sweepCalculator, evaluator);
    var sealedPowerCalculator = new SealedPowerCalculator<T>(sealedSmallSignalCalculator, driverExcitationCalculator, sweepCalculator, evaluator);
    var sealedExcursionCalculator = new SealedExcursionCalculator<T>(sealedSmallSignalCalculator, sweepCalculator, driverExcitationCalculator);
    var sealedSplCalculator = new SealedSplCalculator<T>(sealedSmallSignalCalculator, sweepCalculator, driverExcitationCalculator, evaluator);
    var sealedGroupDelayCalculator = new SealedGroupDelayCalculator<T>(sealedTransferFunctionCalculator, evaluator);

    return new SealedParallelCalculationsOrchestrator<T>(kernel, effectiveDriverResolver, sealedValuesResolver,
        sealedFrequencyResponseCalculator, sealedImpedanceCalculator,
        sealedCurrentCalculator, sealedPowerCalculator,
        sealedExcursionCalculator, sealedSplCalculator,
        sealedGroupDelayCalculator);
  }
}
