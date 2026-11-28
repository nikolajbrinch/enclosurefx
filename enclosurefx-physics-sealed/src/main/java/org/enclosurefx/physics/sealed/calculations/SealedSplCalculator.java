package org.enclosurefx.physics.sealed.calculations;

import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;

import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.SplResponse;
import org.enclosurefx.physics.SplResponsePoint;
import org.enclosurefx.physics.SplResult;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.formulas.AcousticConstants;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.physics.sealed.EffectiveSealedEnclosureValues;

public final class SealedSplCalculator<T> {

  private final SealedDriverSmallSignalCalculator<T> smallSignalCalculator;
  private final FrequencySweepCalculator<T> sweepCalculator;
  private final DriverExcitationCalculator<T> excitationCalculator;
  private final ValueEvaluator<T> evaluator;

  public SealedSplCalculator(SealedDriverSmallSignalCalculator<T> smallSignalCalculator, FrequencySweepCalculator<T> sweepCalculator,
      DriverExcitationCalculator<T> excitationCalculator, ValueEvaluator<T> evaluator) {

    this.smallSignalCalculator = smallSignalCalculator;
    this.sweepCalculator = sweepCalculator;
    this.excitationCalculator = excitationCalculator;
    this.evaluator = evaluator;
  }

  public SplResult calculate(EffectiveSealedEnclosureValues<T> values, Voltage voltage, FrequencySweep sweep) {
    return calculate(values, voltage, List.of(), sweep);
  }

  public SplResult calculate(EffectiveSealedEnclosureValues<T> values, Voltage voltage, List<Filter> filters, FrequencySweep sweep) {

    var driver = values.driver();

    var airDensity = evaluator.apply(AcousticConstants.AIR_DENSITY.kilogramsPerCubicMetre());

    var twoPi = evaluator.apply(FormulaConstants.TWO_PI);

    var sd = driver.sd();

    var referenceSoundPressure = evaluator.apply(AcousticConstants.REFERENCE_SOUND_PRESSURE.pascals());

    var referenceDistance = evaluator.one();
    var twenty = evaluator.fromInt(20);

    var frequencies = sweepCalculator.calculate(sweep);
    var points = new ArrayList<SplResponsePoint>(frequencies.size());

    for (var frequency : frequencies) {
      var frequencyHz = evaluator.apply(frequency.hertz());

      var excitation = excitationCalculator.calculate(voltage, filters, frequency);
      var state = smallSignalCalculator.calculate(values, frequency, excitation);

      var velocity = state.value().velocity();

      var velocityReal = evaluator.apply(velocity.real().metresPerSecond());

      var velocityImaginary = evaluator.apply(velocity.imaginary().metresPerSecond());

      var velocityMagnitude = evaluator.hypot(velocityReal, velocityImaginary);

      var volumeVelocity = evaluator.multiply(sd, velocityMagnitude);

      var omega = evaluator.multiply(twoPi, frequencyHz);

      /*
       * Half-space (2*pi) monopole approximation
       * at one metre:
       *
       * |p| = rho * omega * |U| / (2*pi*r)
       */
      var pressureNumerator = evaluator.multiply(evaluator.multiply(airDensity, omega), volumeVelocity);
      var pressureDenominator = evaluator.multiply(twoPi, referenceDistance);
      var pressure = evaluator.divide(pressureNumerator, pressureDenominator);

      /*
       * SPL = 20 * log10(p / pref)
       */
      var pressureRatio = evaluator.divide(pressure, referenceSoundPressure);
      var spl = evaluator.multiply(twenty, evaluator.log10(pressureRatio));

      points.add(new SplResponsePoint(frequency, new Decibel(evaluator.toValue(spl))));
    }

    return new SplResult(new SplResponse(points), null);
  }
}
