package org.enclosurefx.physics.calculations;

import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.domain.filter.LinkwitzRileyFilter;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.math.function.ValueEvaluator;

public final class LinkwitzRileyTransferFunctionCalculator<T> implements FilterTransferFunctionCalculator<T, LinkwitzRileyFilter> {

  private final ValueEvaluator<T> evaluator;
  private final ButterworthTransferFunctionCalculator<T> butterworth;

  public LinkwitzRileyTransferFunctionCalculator(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
    this.butterworth = new ButterworthTransferFunctionCalculator<>(evaluator);
  }

  @Override
  public ComplexValue calculate(LinkwitzRileyFilter filter, Frequency frequency) {
    var butterworthFilter = new ButterworthFilter(filter.pass(), FilterOrder.of(filter.order().value() / 2), filter.cutoff());
    var transfer = butterworth.calculate(butterworthFilter, frequency);
    var real = evaluator.apply(transfer.real());
    var imaginary = evaluator.apply(transfer.imaginary());
    var squaredReal = evaluator.subtract(evaluator.square(real), evaluator.square(imaginary));
    var squaredImaginary = evaluator.multiply(evaluator.two(), evaluator.multiply(real, imaginary));

    return new ComplexValue(evaluator.toValue(squaredReal), evaluator.toValue(squaredImaginary));
  }
}
