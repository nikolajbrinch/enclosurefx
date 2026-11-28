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
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;

public final class VentedSplCalculator<T> {

  private static final Voltage REFERENCE_VOLTAGE = Voltage.volts("2.83");

  private final VentedFrequencyResponseCalculator<T> responseCalculator;
  private final ValueEvaluator<T> evaluator;
  private final SplResponseAnalyzer<T> responseAnalyzer;

  public VentedSplCalculator(VentedFrequencyResponseCalculator<T> responseCalculator, ValueEvaluator<T> evaluator) {
    this.responseCalculator = responseCalculator;
    this.evaluator = evaluator;
    this.responseAnalyzer = new SplResponseAnalyzer<>(evaluator);
  }

  public SplResult calculate(EffectiveVentedEnclosureValues<T> values, Voltage voltage, List<Filter> filters, FrequencySweep sweep) {
    var frequencyResponseResult = responseCalculator.calculate(values, filters, sweep);
    var frequencyResponse = frequencyResponseResult.response();
    var frequencyResponseMetrics = frequencyResponseResult.metrics();
    var voltageSensitivity = values.driver().characteristics().voltageSensitivity();
    var inputVoltage = evaluator.apply(voltage.volts());
    var referenceVoltage = evaluator.apply(REFERENCE_VOLTAGE.volts());
    var twenty = evaluator.fromInt(20);
    var voltageGain = evaluator.multiply(twenty, evaluator.log10(evaluator.divide(inputVoltage, referenceVoltage)));
    var points = new ArrayList<SplResponsePoint>(frequencyResponse.points().size());

    for (var point : frequencyResponse.points()) {
      var responseDb = evaluator.apply(point.magnitude().decibels());
      var spl = evaluator.add(evaluator.add(voltageSensitivity, voltageGain), responseDb);

      points.add(new SplResponsePoint(point.frequency(), new Decibel(evaluator.toValue(spl))));
    }

    var response = new SplResponse(points);
    var metrics = responseAnalyzer.analyze(response, frequencyResponseMetrics);

    return new SplResult(response, metrics);
  }
}
