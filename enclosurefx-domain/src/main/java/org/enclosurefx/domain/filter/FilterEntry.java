package org.enclosurefx.domain.filter;

public record FilterEntry(
    FilterId id,
    Filter filter,
    boolean enabled
) {

  public FilterEntry withEnabled(boolean enabled) {
    return new FilterEntry(id, filter, enabled);
  }
}
