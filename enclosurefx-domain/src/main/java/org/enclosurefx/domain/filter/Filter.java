package org.enclosurefx.domain.filter;

import java.util.List;

public sealed interface Filter
    permits ButterworthFilter, BesselFilter, LinkwitzRileyFilter {

  List<FilterOrder> allowedOrders();

  FilterPass pass();

  FilterOrder order();

  org.enclosurefx.domain.quantity.Frequency cutoff();

}
