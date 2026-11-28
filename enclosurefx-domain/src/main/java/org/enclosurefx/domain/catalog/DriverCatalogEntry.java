package org.enclosurefx.domain.catalog;

import org.enclosurefx.domain.driver.Driver;
import org.enclosurefx.domain.loudspeaker.DriverId;

public record DriverCatalogEntry(
    DriverId id,
    DriverSource source,
    Driver driver) {

  public boolean editable() {
    return source == DriverSource.USER;
  }
}
