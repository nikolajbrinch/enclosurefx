package org.enclosurefx.physics.sealed.calculations;

import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.quantity.Power;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.PowerResponse;
import org.enclosurefx.physics.PowerResponsePoint;
import org.enclosurefx.physics.PowerResult;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.sealed.EffectiveSealedEnclosureValues;

public final class SealedPowerCalculator<T> {

  private final SealedDriverSmallSignalCalculator<T> smallSignalCalculator;
  private final DriverExcitationCalculator<T> excitationCalculator;
  private final FrequencySweepCalculator<T> sweepCalculator;
  private final ValueEvaluator<T> evaluator;

  public SealedPowerCalculator(
      SealedDriverSmallSignalCalculator<T> smallSignalCalculator,
      DriverExcitationCalculator<T> excitationCalculator,
      FrequencySweepCalculator<T> sweepCalculator,
      ValueEvaluator<T> evaluator) {

    this.smallSignalCalculator = smallSignalCalculator;
    this.excitationCalculator = excitationCalculator;
    this.sweepCalculator = sweepCalculator;
    this.evaluator = evaluator;
  }

  public PowerResult calculate(
      EffectiveSealedEnclosureValues<T> values,
      Voltage voltage,
      List<Filter> filters,
      FrequencySweep sweep) {

    var frequencies = sweepCalculator.calculate(sweep);
    var points = new ArrayList<PowerResponsePoint>(frequencies.size());

    for (var frequency : frequencies) {
      var excitation = excitationCalculator.calculate(
          voltage,
          filters,
          frequency);

      var state = smallSignalCalculator.calculate(
          values,
          frequency,
          excitation);

      var current = state.value().current();

      /*
       * Active electrical power:
       *
       * P = Re(U * conjugate(I))
       *
       * P = Ur*Ir + Ui*Ii
       *
       * Voltage and current are RMS phasors.
       */
      var voltageReal = evaluator.apply(excitation.real().volts());
      var voltageImaginary = evaluator.apply(excitation.imaginary().volts());

      var currentReal = evaluator.apply(current.real().amperes());
      var currentImaginary = evaluator.apply(current.imaginary().amperes());

      var realPower = evaluator.add(
          evaluator.multiply(voltageReal, currentReal),
          evaluator.multiply(voltageImaginary, currentImaginary));

      points.add(new PowerResponsePoint(
          frequency,
          Power.watts(evaluator.toValue(realPower))));
    }

    return new PowerResult(
        new PowerResponse(points),
        null);
  }
}
