package org.enclosurefx.domain.loudspeaker;

import java.util.Objects;
import java.util.UUID;

public record DriverId(UUID value) {

  public DriverId {
    Objects.requireNonNull(value);
  }

  public static DriverId create() {
    return new DriverId(UUID.randomUUID());
  }
}
