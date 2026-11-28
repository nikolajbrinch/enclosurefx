package org.enclosurefx.physics.vented.calculations;

import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.quantity.Time;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.GroupDelayResponse;
import org.enclosurefx.physics.GroupDelayResponseMetrics;
import org.enclosurefx.physics.GroupDelayResponsePoint;
import org.enclosurefx.physics.GroupDelayResult;
import org.enclosurefx.physics.analysis.MaximumResponseAnalyzer;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;

public final class VentedGroupDelayCalculator<T> {

  private final VentedSystemTransferFunctionCalculator<T> transferFunctionCalculator;
  private final ValueEvaluator<T> evaluator;
  private final MaximumResponseAnalyzer<T, Time> responseAnavlyser;

  public VentedGroupDelayCalculator(VentedSystemTransferFunctionCalculator<T> transferFunctionCalculator, ValueEvaluator<T> evaluator) {
    this.transferFunctionCalculator = transferFunctionCalculator;
    this.evaluator = evaluator;
    this.responseAnavlyser = new MaximumResponseAnalyzer<>(evaluator, Time::milliseconds);
  }

  public GroupDelayResult calculate(EffectiveVentedEnclosureValues<T> values, List<Filter> filters, FrequencySweep sweep) {
    var transferFunction = transferFunctionCalculator.calculate(values, filters, sweep);
    var transferFunctionPoints = transferFunction.points();
    var phases = new ArrayList<T>(transferFunctionPoints.size());
    var pi = evaluator.pi();
    var twoPi = evaluator.multiply(evaluator.two(), pi);
    var negativePi = evaluator.negate(pi);

    /*
     * Calculate and unwrap phase.
     */
    for (var i = 0; i < transferFunctionPoints.size(); i++) {
      var value = transferFunctionPoints.get(i).value();
      var real = evaluator.apply(value.real());
      var imaginary = evaluator.apply(value.imaginary());
      var phase = evaluator.atan2(imaginary, real);

      if (i > 0) {
        var previous = phases.get(i - 1);

        while (evaluator.compare(evaluator.subtract(phase, previous), pi) > 0) {

          phase = evaluator.subtract(phase, twoPi);
        }

        while (evaluator.compare(evaluator.subtract(phase, previous), negativePi) < 0) {

          phase = evaluator.add(phase, twoPi);
        }
      }

      phases.add(phase);
    }

    var points = new ArrayList<GroupDelayResponsePoint>(transferFunctionPoints.size());

    /*
     * Group delay:
     *
     * tau = -d(phi) / d(omega)
     */
    for (var i = 0; i < transferFunctionPoints.size(); i++) {
      int left;
      int right;

      if (i == 0) {
        left = 0;
        right = 1;
      } else if (i == transferFunctionPoints.size() - 1) {
        left = i - 1;
        right = i;
      } else {
        left = i - 1;
        right = i + 1;
      }

      var f1 = evaluator.apply(transferFunctionPoints.get(left).frequency().hertz());
      var f2 = evaluator.apply(transferFunctionPoints.get(right).frequency().hertz());
      var deltaPhase = evaluator.subtract(phases.get(right), phases.get(left));
      var deltaFrequency = evaluator.subtract(f2, f1);
      var deltaOmega = evaluator.multiply(twoPi, deltaFrequency);
      var groupDelaySeconds = evaluator.negate(evaluator.divide(deltaPhase, deltaOmega));

      points.add(
          new GroupDelayResponsePoint(transferFunctionPoints.get(i).frequency(), Time.seconds(evaluator.toValue(groupDelaySeconds))));
    }

    return new GroupDelayResult(
        new GroupDelayResponse(points),
        new GroupDelayResponseMetrics(responseAnavlyser.analyze(points)));
  }
}
