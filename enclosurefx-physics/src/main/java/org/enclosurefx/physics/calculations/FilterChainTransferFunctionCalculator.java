package org.enclosurefx.physics.calculations;

import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.math.ComplexMath;


public final class FilterChainTransferFunctionCalculator<T> {

  private final FilterTransferFunctionDispatcher<T> dispatcher;
  private final ComplexMath<T> complexMath;

  public FilterChainTransferFunctionCalculator(ValueEvaluator<T> evaluator) {
    this.dispatcher = new FilterTransferFunctionDispatcher<>(evaluator);
    this.complexMath = new ComplexMath<>(evaluator);
  }

  public ComplexValue calculate(List<Filter> filters, Frequency frequency) {
    var transfer = complexMath.one();

    for (var filter : filters) {
      var filterTransfer = complexMath.fromValue(dispatcher.calculate(filter, frequency));

      transfer = complexMath.multiply(transfer, filterTransfer);
    }

    return complexMath.toValue(transfer);
  }
}
