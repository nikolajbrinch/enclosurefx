package org.enclosurefx.physics.sealed.calculations;

import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;

import org.enclosurefx.domain.quantity.Time;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.GroupDelayResponse;
import org.enclosurefx.physics.GroupDelayResponsePoint;
import org.enclosurefx.physics.GroupDelayResult;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.physics.sealed.EffectiveSealedEnclosureValues;
import org.enclosurefx.physics.sealed.SealedTransferFunctionResponse;

public final class SealedGroupDelayCalculator<T> {

  private final SealedTransferFunctionCalculator<T> transferFunctionCalculator;
  private final ValueEvaluator<T> evaluator;

  public SealedGroupDelayCalculator(
      SealedTransferFunctionCalculator<T> transferFunctionCalculator,
      ValueEvaluator<T> evaluator) {

    this.transferFunctionCalculator = transferFunctionCalculator;
    this.evaluator = evaluator;
  }

  public GroupDelayResult calculate(
      EffectiveSealedEnclosureValues<T> values,
      FrequencySweep sweep) {

    return calculate(values, List.of(), sweep);
  }

  public GroupDelayResult calculate(
      EffectiveSealedEnclosureValues<T> values, List<Filter> filters, FrequencySweep sweep) {
    var transferFunction = transferFunctionCalculator.calculate(values, filters, sweep);

    return calculateGroupDelay(transferFunction);
  }

  private GroupDelayResult calculateGroupDelay(
      SealedTransferFunctionResponse transferFunction) {

    var transferFunctionPoints = transferFunction.points();

    if (transferFunctionPoints.size() < 3) {
      return new GroupDelayResult(
          new GroupDelayResponse(List.of()),
          null);
    }

    var phases = unwrapPhases(transferFunction);
    var twoPi = evaluator.apply(FormulaConstants.TWO_PI);

    var points =
        new ArrayList<GroupDelayResponsePoint>(
            transferFunctionPoints.size() - 2);

    for (int i = 1; i < transferFunctionPoints.size() - 1; i++) {
      var previous = transferFunctionPoints.get(i - 1);
      var current = transferFunctionPoints.get(i);
      var next = transferFunctionPoints.get(i + 1);

      var previousOmega =
          evaluator.multiply(
              twoPi,
              evaluator.apply(
                  previous.frequency().hertz()
              )
          );

      var nextOmega =
          evaluator.multiply(
              twoPi,
              evaluator.apply(
                  next.frequency().hertz()
              )
          );

      var phaseDifference =
          evaluator.subtract(
              phases.get(i + 1),
              phases.get(i - 1)
          );

      var omegaDifference =
          evaluator.subtract(
              nextOmega,
              previousOmega
          );

      var groupDelaySeconds =
          evaluator.negate(
              evaluator.divide(
                  phaseDifference,
                  omegaDifference
              )
          );

      points.add(
          new GroupDelayResponsePoint(
              current.frequency(),
              Time.seconds(
                  evaluator.toValue(
                      groupDelaySeconds
                  )
              )
          )
      );
    }

    return new GroupDelayResult(
        new GroupDelayResponse(points),
        null);
  }

  private List<T> unwrapPhases(
      SealedTransferFunctionResponse transferFunction) {

    var points = transferFunction.points();
    var phases = new ArrayList<T>(points.size());

    var pi = evaluator.pi();
    var twoPi =
        evaluator.multiply(
            evaluator.two(),
            pi
        );
    var negativePi =
        evaluator.negate(pi);

    var first = points.getFirst().value();

    var previous =
        evaluator.atan2(
            evaluator.apply(first.imaginary()),
            evaluator.apply(first.real())
        );

    phases.add(previous);

    for (int i = 1; i < points.size(); i++) {
      var response = points.get(i).value();

      var phase =
          evaluator.atan2(
              evaluator.apply(response.imaginary()),
              evaluator.apply(response.real())
          );

      while (evaluator.compare(
          evaluator.subtract(phase, previous),
          pi) > 0) {

        phase =
            evaluator.subtract(
                phase,
                twoPi
            );
      }

      while (evaluator.compare(
          evaluator.subtract(phase, previous),
          negativePi) < 0) {

        phase =
            evaluator.add(
                phase,
                twoPi
            );
      }

      phases.add(phase);
      previous = phase;
    }

    return phases;
  }
}
