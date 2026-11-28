package org.enclosurefx.physics.vented.calculations;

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
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;

public final class VentedPowerCalculator<T> {

  private final VentedDriverSmallSignalCalculator<T> smallSignalCalculator;
  private final DriverExcitationCalculator<T> excitationCalculator;
  private final FrequencySweepCalculator<T> sweepCalculator;
  private final ValueEvaluator<T> evaluator;

  public VentedPowerCalculator(
      VentedDriverSmallSignalCalculator<T> smallSignalCalculator,
      DriverExcitationCalculator<T> excitationCalculator,
      FrequencySweepCalculator<T> sweepCalculator,
      ValueEvaluator<T> evaluator
  ) {
    this.smallSignalCalculator = smallSignalCalculator;
    this.excitationCalculator = excitationCalculator;
    this.sweepCalculator = sweepCalculator;
    this.evaluator = evaluator;
  }

  public PowerResult calculate(
      EffectiveVentedEnclosureValues<T> values,
      Voltage voltage,
      List<Filter> filters,
      FrequencySweep sweep
  ) {
    var frequencies = sweepCalculator.calculate(sweep);
    var points = new ArrayList<PowerResponsePoint>(frequencies.size());

    for (var frequency : frequencies) {
      var excitation = excitationCalculator.calculate(voltage, filters, frequency);
      var state = smallSignalCalculator.calculate(values, frequency, excitation);
      var current = state.value().current();

      var realPower = evaluator.multiply(
          evaluator.apply(excitation.real().volts()),
          evaluator.apply(current.real().amperes())
      );

      var imaginaryPower = evaluator.multiply(
          evaluator.apply(excitation.imaginary().volts()),
          evaluator.apply(current.imaginary().amperes())
      );

      var power = evaluator.add(realPower, imaginaryPower);

      points.add(new PowerResponsePoint(
          frequency,
          Power.watts(evaluator.toValue(power))
      ));
    }

    return new PowerResult(new PowerResponse(points), null);
  }
}
