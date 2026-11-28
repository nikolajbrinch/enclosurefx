package org.enclosurefx.domain.filter;

import java.util.Objects;
import java.util.UUID;

public record FilterId(UUID value) {

  public FilterId {
    Objects.requireNonNull(value);
  }

  public static FilterId create() {
    return new FilterId(UUID.randomUUID());
  }
}
