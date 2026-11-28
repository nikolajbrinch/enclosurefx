package org.enclosurefx.ui.design;

import org.enclosurefx.ui.i18n.Messages;

import java.util.List;
import java.util.Objects;
import org.enclosurefx.domain.filter.BesselFilter;
import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.filter.LinkwitzRileyFilter;
import org.enclosurefx.domain.quantity.Frequency;

/** A typed UI choice combining a filter family with its pass direction. */
record FilterChoice(Class<? extends Filter> family, FilterPass pass) {

  static final List<FilterChoice> VALUES = List.of(
      new FilterChoice(ButterworthFilter.class, FilterPass.LOW),
      new FilterChoice(ButterworthFilter.class, FilterPass.HIGH),
      new FilterChoice(BesselFilter.class, FilterPass.LOW),
      new FilterChoice(BesselFilter.class, FilterPass.HIGH),
      new FilterChoice(LinkwitzRileyFilter.class, FilterPass.LOW),
      new FilterChoice(LinkwitzRileyFilter.class, FilterPass.HIGH));

  FilterChoice {
    Objects.requireNonNull(family, "family");
    Objects.requireNonNull(pass, "pass");
    if (family != ButterworthFilter.class
        && family != BesselFilter.class
        && family != LinkwitzRileyFilter.class) {
      throw new IllegalArgumentException("Unsupported filter family: " + family.getName());
    }
  }

  static FilterChoice from(Filter filter) {
    return new FilterChoice(switch (filter) {
      case ButterworthFilter ignored -> ButterworthFilter.class;
      case BesselFilter ignored -> BesselFilter.class;
      case LinkwitzRileyFilter ignored -> LinkwitzRileyFilter.class;
    }, filter.pass());
  }

  List<FilterOrder> allowedOrders() {
    if (family == ButterworthFilter.class) {
      return ButterworthFilter.ALLOWED_ORDERS;
    }
    if (family == BesselFilter.class) {
      return BesselFilter.ALLOWED_ORDERS;
    }
    return LinkwitzRileyFilter.ALLOWED_ORDERS;
  }

  Filter create(FilterOrder order, double cutoffHertz) {
    var cutoff = Frequency.hertz(Double.toString(cutoffHertz));
    if (family == ButterworthFilter.class) {
      return new ButterworthFilter(pass, order, cutoff);
    }
    if (family == BesselFilter.class) {
      return new BesselFilter(pass, order, cutoff);
    }
    return new LinkwitzRileyFilter(pass, order, cutoff);
  }

  String displayName() {
    return Messages.get("design_filter_choice_" + familyKey() + "_" + passKey());
  }

  private String familyKey() {
    if (family == ButterworthFilter.class) {
      return "butterworth";
    }
    if (family == BesselFilter.class) {
      return "bessel";
    }
    return "linkwitz_riley";
  }

  private String passKey() {
    return switch (pass) {
      case LOW -> "low";
      case HIGH -> "high";
    };
  }
}
