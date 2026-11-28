package org.enclosurefx.physics.vented.calculations;

import java.util.ArrayList;
import java.util.List;

import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.quantity.Velocity;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.PortVelocityResponse;
import org.enclosurefx.physics.PortVelocityResponseMetrics;
import org.enclosurefx.physics.PortVelocityResponsePoint;
import org.enclosurefx.physics.PortVelocityResult;
import org.enclosurefx.physics.analysis.MaximumResponseAnalyzer;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;

public final class VentedPortVelocityCalculator<T> {

  private final VentedDriverSmallSignalCalculator<T> smallSignalCalculator;
  private final DriverExcitationCalculator<T> excitationCalculator;
  private final FrequencySweepCalculator<T> sweepCalculator;
  private final ValueEvaluator<T> evaluator;
  private final MaximumResponseAnalyzer<T, Velocity> portVelocityAnalyzer;

  public VentedPortVelocityCalculator(VentedDriverSmallSignalCalculator<T> smallSignalCalculator,
      DriverExcitationCalculator<T> excitationCalculator, FrequencySweepCalculator<T> sweepCalculator, ValueEvaluator<T> evaluator) {
    this.smallSignalCalculator = smallSignalCalculator;
    this.excitationCalculator = excitationCalculator;
    this.sweepCalculator = sweepCalculator;
    this.evaluator = evaluator;
    this.portVelocityAnalyzer =
        new MaximumResponseAnalyzer<>(
            evaluator,
            Velocity::metresPerSecond
        );
  }

  public PortVelocityResult calculate(EffectiveVentedEnclosureValues<T> values, Voltage voltage, List<Filter> filters,
      FrequencySweep sweep) {
    var frequencies = sweepCalculator.calculate(sweep);
    var points = new ArrayList<PortVelocityResponsePoint>(frequencies.size());
    var sqrtTwo = evaluator.sqrt(evaluator.two());

    for (var frequency : frequencies) {
      var excitation = excitationCalculator.calculate(voltage, filters, frequency);
      var state = smallSignalCalculator.calculate(values, frequency, excitation);
      var velocity = state.value().portVelocity();
      var magnitude = evaluator.multiply(sqrtTwo,
          evaluator.hypot(evaluator.apply(velocity.real().metresPerSecond()), evaluator.apply(velocity.imaginary().metresPerSecond())));

      points.add(new PortVelocityResponsePoint(frequency, Velocity.metresPerSecond(evaluator.toValue(magnitude))));
    }

    return new PortVelocityResult(
        new PortVelocityResponse(points),
        new PortVelocityResponseMetrics(portVelocityAnalyzer.analyze(points)));
  }
}
