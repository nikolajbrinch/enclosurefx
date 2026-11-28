package org.enclosurefx.physics.vented.calculations;

import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.SplResponse;
import org.enclosurefx.physics.SplResponsePoint;
import org.enclosurefx.physics.SplResult;
import org.enclosurefx.physics.analysis.SplResponseAnalyzer;
import org.enclosurefx.physics.calculations.DriverExcitationCalculator;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.formulas.AcousticConstants;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;

public final class VentedSplCalculator<T> {

  private final VentedAcousticPressureCalculator<T> pressureCalculator;
  private final VentedFrequencyResponseCalculator<T> responseCalculator;
  private final FrequencySweepCalculator<T> sweepCalculator;
  private final DriverExcitationCalculator<T> excitationCalculator;
  private final ValueEvaluator<T> evaluator;
  private final SplResponseAnalyzer<T> responseAnalyzer;

  public VentedSplCalculator(
      VentedAcousticPressureCalculator<T> pressureCalculator,
      VentedFrequencyResponseCalculator<T> responseCalculator,
      FrequencySweepCalculator<T> sweepCalculator,
      DriverExcitationCalculator<T> excitationCalculator,
      ValueEvaluator<T> evaluator) {
    this.pressureCalculator = pressureCalculator;
    this.responseCalculator = responseCalculator;
    this.sweepCalculator = sweepCalculator;
    this.excitationCalculator = excitationCalculator;
    this.evaluator = evaluator;
    this.responseAnalyzer = new SplResponseAnalyzer<>(evaluator);
  }

  public SplResult calculate(EffectiveVentedEnclosureValues<T> values, Voltage voltage,
      List<Filter> filters, FrequencySweep sweep) {

    // The frequency-response shape and its F3/F6/F10 metrics are still
    // calculated from the same physical transfer function as before.
    var frequencyResponseMetrics = responseCalculator.calculate(values, filters, sweep).metrics();
    var frequencies = sweepCalculator.calculate(sweep);
    var points = new ArrayList<SplResponsePoint>(frequencies.size());
    var referencePressure = evaluator.apply(AcousticConstants.REFERENCE_SOUND_PRESSURE.pascals());
    var twenty = evaluator.fromInt(20);

    for (var frequency : frequencies) {
      // Apply the full complex filter chain to the input RMS voltage.
      var excitation = excitationCalculator.calculate(voltage, filters, frequency);
      var pressure = pressureCalculator.calculate(values, frequency, excitation).value();
      var real = evaluator.apply(pressure.real().pascals());
      var imaginary = evaluator.apply(pressure.imaginary().pascals());
      var magnitude = evaluator.hypot(real, imaginary);
      var spl = evaluator.multiply(twenty,
          evaluator.log10(evaluator.divide(magnitude, referencePressure)));

      points.add(new SplResponsePoint(frequency, new Decibel(evaluator.toValue(spl))));
    }

    var response = new SplResponse(points);
    return new SplResult(response, responseAnalyzer.analyze(response, frequencyResponseMetrics));
  }
}
