package org.enclosurefx.domain.filter;

import java.util.List;
import java.util.Objects;
import org.enclosurefx.domain.quantity.Frequency;

/** Linkwitz-Riley analogue filter; only even orders 2, 4, 6 and 8 are valid. */
public record LinkwitzRileyFilter(FilterPass pass, FilterOrder order, Frequency cutoff)
    implements Filter {

  public static final List<FilterOrder> ALLOWED_ORDERS = List.of(
      FilterOrder.of(2), FilterOrder.of(4), FilterOrder.of(6), FilterOrder.of(8));

  public LinkwitzRileyFilter {
    Objects.requireNonNull(pass);
    Objects.requireNonNull(order);
    Objects.requireNonNull(cutoff);
    if (!ALLOWED_ORDERS.contains(order)) {
      throw new IllegalArgumentException("Linkwitz-Riley filter order must be 2, 4, 6 or 8");
    }
  }

  @Override
  public List<FilterOrder> allowedOrders() {
    return ALLOWED_ORDERS;
  }
}
