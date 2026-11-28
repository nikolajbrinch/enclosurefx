package org.enclosurefx.domain.filter;

import java.util.List;
import java.util.Objects;
import org.enclosurefx.domain.quantity.Frequency;

/** Butterworth analogue filter with selectable pass band and order. */
public record ButterworthFilter(FilterPass pass, FilterOrder order, Frequency cutoff)
    implements Filter {

  public static final List<FilterOrder> ALLOWED_ORDERS = List.of(
      FilterOrder.of(1), FilterOrder.of(2), FilterOrder.of(3), FilterOrder.of(4),
      FilterOrder.of(5), FilterOrder.of(6), FilterOrder.of(7), FilterOrder.of(8));

  public ButterworthFilter {
    Objects.requireNonNull(pass);
    Objects.requireNonNull(order);
    Objects.requireNonNull(cutoff);
    if (!ALLOWED_ORDERS.contains(order)) {
      throw new IllegalArgumentException("Butterworth filter order must be 1..8");
    }
  }

  @Override
  public List<FilterOrder> allowedOrders() {
    return ALLOWED_ORDERS;
  }
}
