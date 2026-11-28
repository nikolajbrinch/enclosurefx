package org.enclosurefx.physics.calculations;

import java.util.List;

import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.quantity.ComplexQuantity;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.math.ComplexMath;

public final class DriverExcitationCalculator<T> {

  private final FilterChainTransferFunctionCalculator<T> filterChainCalculator;
  private final ValueEvaluator<T> evaluator;
  private final ComplexMath<T> complexMath;

  public DriverExcitationCalculator(FilterChainTransferFunctionCalculator<T> filterChainCalculator, ValueEvaluator<T> evaluator) {
    this.filterChainCalculator = filterChainCalculator;
    this.evaluator = evaluator;
    this.complexMath = new ComplexMath<>(evaluator);
  }

  public ComplexQuantity<Voltage> calculate(Voltage voltage, List<Filter> filters, Frequency frequency) {
    var transfer = complexMath.fromValue(filterChainCalculator.calculate(filters, frequency));
    var volts = evaluator.apply(voltage.volts());
    var real = evaluator.multiply(volts, transfer.real());
    var imaginary = evaluator.multiply(volts, transfer.imaginary());

    return new ComplexQuantity<>(Voltage.volts(evaluator.toValue(real)), Voltage.volts(evaluator.toValue(imaginary)));
  }
}
