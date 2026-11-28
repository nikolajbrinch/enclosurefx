package org.enclosurefx.domain.filter;

public record FilterOrder(int value) {

  public FilterOrder {
    if (value < 1 || value > 8) {
      throw new IllegalArgumentException("Filter order must be 1..8");
    }
  }

  public static FilterOrder of(int value) {
    return new FilterOrder(value);
  }
}
