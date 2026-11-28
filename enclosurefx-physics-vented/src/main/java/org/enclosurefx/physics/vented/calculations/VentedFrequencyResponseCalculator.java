package org.enclosurefx.physics.vented.calculations;

import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencyResponse;
import org.enclosurefx.physics.FrequencyResponsePoint;
import org.enclosurefx.physics.FrequencyResponseResult;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.analysis.FrequencyResponseAnalyzer;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;

public final class VentedFrequencyResponseCalculator<T> {

  private final VentedSystemTransferFunctionCalculator<T> transferFunctionCalculator;
  private final ValueEvaluator<T> evaluator;
  private final FrequencyResponseAnalyzer<T> responseAnalyzer;

  public VentedFrequencyResponseCalculator(VentedSystemTransferFunctionCalculator<T> transferFunctionCalculator,
      ValueEvaluator<T> evaluator) {

    this.transferFunctionCalculator = transferFunctionCalculator;
    this.evaluator = evaluator;
    this.responseAnalyzer = new FrequencyResponseAnalyzer<>(evaluator);
  }

  public FrequencyResponseResult calculate(EffectiveVentedEnclosureValues<T> values, List<Filter> filters, FrequencySweep sweep) {
    var transferFunction = transferFunctionCalculator.calculate(values, filters, sweep);
    var transferFunctionPoints = transferFunction.points();
    var points = new ArrayList<FrequencyResponsePoint>(transferFunctionPoints.size());
    var ten = evaluator.fromInt(10);

    for (var point : transferFunctionPoints) {
      var value = point.value();
      var real = evaluator.apply(value.real());
      var imaginary = evaluator.apply(value.imaginary());
      var magnitudeSquared = evaluator.add(evaluator.square(real), evaluator.square(imaginary));
      var magnitudeDb = evaluator.multiply(ten, evaluator.log10(magnitudeSquared));

      points.add(new FrequencyResponsePoint(point.frequency(), new Decibel(evaluator.toValue(magnitudeDb))));
    }

    var response = new FrequencyResponse(points);

    return new FrequencyResponseResult(response, responseAnalyzer.analyze(response));
  }
}
