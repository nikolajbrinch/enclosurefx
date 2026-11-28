package org.enclosurefx.physics.calculations;

import org.enclosurefx.domain.filter.BesselFilter;
import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.filter.LinkwitzRileyFilter;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.math.function.ValueEvaluator;

public final class FilterTransferFunctionDispatcher<T> {

  private final ButterworthTransferFunctionCalculator<T> butterworth;
  private final LinkwitzRileyTransferFunctionCalculator<T> linkwitzRiley;
  private final BesselTransferFunctionCalculator<T> besselCalculator;

  public FilterTransferFunctionDispatcher(ValueEvaluator<T> evaluator) {
    this.butterworth = new ButterworthTransferFunctionCalculator<>(evaluator);
    this.linkwitzRiley = new LinkwitzRileyTransferFunctionCalculator<>(evaluator);
    this.besselCalculator = new BesselTransferFunctionCalculator<>(evaluator);
  }

  public ComplexValue calculate(Filter filter, Frequency frequency) {
    return switch (filter) {
      case ButterworthFilter butterworthFilter -> butterworth.calculate(butterworthFilter, frequency);
      case LinkwitzRileyFilter linkwitzRileyFilter -> linkwitzRiley.calculate(linkwitzRileyFilter, frequency);
      case BesselFilter besselFilter -> besselCalculator.calculate(besselFilter, frequency);
    };
  }
}
