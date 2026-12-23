package org.enclosurefx.physics.vented.calculations;

import java.util.Optional;
import org.enclosurefx.physics.calculations.CalculationInputs;
import org.enclosurefx.domain.port.EndCorrectionCoefficient;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.PortGeometryAreaCalculator;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Velocity;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.physics.vented.formulas.PortFormulas;

public final class PortCalculator {

  private final PortGeometryAreaCalculator portGeometryAreaCalculator = new PortGeometryAreaCalculator();

  public Optional<Frequency> tuningFrequency(
      Port port,
      Volume enclosureVolume,
      Velocity speedOfSound
  ) {
    var area = portGeometryAreaCalculator.calculate(port.geometry());

    var length = port.length().optional();

    if (area.isEmpty() || length.isEmpty()
        || !CalculationInputs.positive(enclosureVolume.cubicMetres())
        || !CalculationInputs.positive(area.orElseThrow().squareMetres())
        || !CalculationInputs.positive(length.orElseThrow().metres())) {
      return Optional.empty();
    }

    var coefficient = combinedEndCorrectionCoefficient(port);

    var effectiveLength = PortFormulas.effectiveLength(
        length.orElseThrow(),
        area.orElseThrow(),
        coefficient
    );

    return Optional.of(PortFormulas.tuningFrequency(
        enclosureVolume,
        area.orElseThrow(),
        effectiveLength,
        speedOfSound));
  }

  public Optional<Length> requiredPhysicalLength(
      Port port,
      Volume enclosureVolume,
      Frequency targetTuning,
      Velocity speedOfSound
  ) {
    var area = portGeometryAreaCalculator.calculate(port.geometry());

    if (area.isEmpty()
        || !CalculationInputs.positive(enclosureVolume.cubicMetres())
        || !CalculationInputs.positive(targetTuning.hertz())
        || !CalculationInputs.positive(area.orElseThrow().squareMetres())) {
      return Optional.empty();
    }

    var coefficient = combinedEndCorrectionCoefficient(port);

    // A non-positive result is a valid calculation of an impossible geometry.
    // Preserve it for diagnostics; the model validation decides if it can be used.
    var physicalLength = PortFormulas.requiredPhysicalLength(
        enclosureVolume, area.orElseThrow(), targetTuning, speedOfSound, coefficient);
    return Optional.of(physicalLength);
  }

  private EndCorrectionCoefficient combinedEndCorrectionCoefficient(
      Port port
  ) {
    return new EndCorrectionCoefficient(
        port.inlet().endCorrectionCoefficient().value()
            .add(
                port.outlet().endCorrectionCoefficient().value()
            )
    );
  }
}
