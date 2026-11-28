package org.enclosurefx.ui.design;

import org.enclosurefx.domain.filter.BesselFilter;
import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.filter.LinkwitzRileyFilter;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.ui.i18n.Messages;

public final class FilterDescription<T> {

  private final ValueEvaluator<T> evaluator;

  public FilterDescription(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
  }

  public String describe(Filter filter) {
    var highPass = filter.pass() == org.enclosurefx.domain.filter.FilterPass.HIGH;
    var key = switch (filter) {
      case ButterworthFilter ignored -> highPass
          ? "design_filter_description_butterworth_high"
          : "design_filter_description_butterworth_low";
      case BesselFilter ignored -> highPass
          ? "design_filter_description_bessel_high"
          : "design_filter_description_bessel_low";
      case LinkwitzRileyFilter ignored -> highPass
          ? "design_filter_description_linkwitz_riley_high"
          : "design_filter_description_linkwitz_riley_low";
    };
    return Messages.get(key, filter.order().value(), evaluator.toDouble(evaluator.apply(filter.cutoff().hertz())));
  }

}
