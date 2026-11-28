package org.enclosurefx.serialization.v1.filter;

import org.enclosurefx.domain.filter.FilterOrder;

public final class FilterOrderMapper {

  public int toDocument(FilterOrder order) {
    return order.value();
  }

  public FilterOrder toDomain(int value) {
    return FilterOrder.of(value);
  }
}
