package org.enclosurefx.domain.loudspeaker;

import java.util.Objects;
import org.enclosurefx.domain.enclosure.Enclosure;
import org.jspecify.annotations.Nullable;

public record Loudspeaker(String name, Enclosure enclosure, @Nullable DriverSelection driver, DriverConfiguration driverConfiguration) {

  public Loudspeaker {
    Objects.requireNonNull(name);
    Objects.requireNonNull(enclosure);
    Objects.requireNonNull(driverConfiguration);
  }

  public Loudspeaker withEnclosure(Enclosure enclosure) {
    return new Loudspeaker(name, enclosure, driver, driverConfiguration);
  }

  public Loudspeaker withDriver(DriverSelection driver) {
    return new Loudspeaker(name, enclosure, driver, driverConfiguration);
  }

  public Loudspeaker withoutDriver() {
    return new Loudspeaker(name, enclosure, null, driverConfiguration);
  }

  public Loudspeaker withName(String name) {
    return new Loudspeaker(name, enclosure, driver, driverConfiguration);
  }

  public Loudspeaker withDriverConfiguration(DriverConfiguration configuration) {
    return new Loudspeaker(name, enclosure, driver, configuration);
  }
}
