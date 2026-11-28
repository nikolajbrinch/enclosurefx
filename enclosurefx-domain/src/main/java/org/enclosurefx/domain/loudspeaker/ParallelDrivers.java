package org.enclosurefx.domain.loudspeaker;

import java.util.Objects;

public record ParallelDrivers(int count, DriverConfiguration configuration) implements DriverConfiguration {

  public ParallelDrivers {
    Objects.requireNonNull(configuration);
    if (count < 2) {
      throw new IllegalArgumentException("Series connection requires at least two elements");
    }
  }
}

