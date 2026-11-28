package org.enclosurefx.application.calculation;

import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.kernel.Kernel;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.calculations.CalculationsOrchestrator;
import org.enclosurefx.physics.calculations.DesignCalculation;
import org.enclosurefx.physics.sealed.calculations.SealedParallelCalculationsOrchestratorFactory;
import org.enclosurefx.physics.vented.calculations.VentedParallelCalculationsOrchestratorFactory;

/** Keeps one numeric type T throughout both calculation chains. */
public final class CalculationEngine<T> implements DesignCalculator {
  private final CalculationsOrchestrator<T> sealed;
  private final CalculationsOrchestrator<T> vented;

  public CalculationEngine(Kernel kernel, ValueEvaluator<T> evaluator) {
    sealed = SealedParallelCalculationsOrchestratorFactory.create(kernel, evaluator);
    vented = VentedParallelCalculationsOrchestratorFactory.create(kernel, evaluator);
  }

  @Override
  public DesignCalculation calculate(LoudspeakerDesign design) {
    return switch (design.loudspeaker().enclosure()) {
      case SealedEnclosure ignored -> sealed.calculate(design);
      case VentedEnclosure ignored -> vented.calculate(design);
      default -> throw new IllegalArgumentException(
          "Unsupported enclosure type: " + design.loudspeaker().enclosure().getClass().getName());
    };
  }
}
