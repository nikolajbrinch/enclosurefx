package org.enclosurefx.driver.catalog.domain;

import java.util.Objects;
import org.enclosurefx.domain.driver.Driver;
import org.enclosurefx.domain.loudspeaker.DriverId;

public record DriverCatalogEntry(
    DriverId id,
    DriverSource source,
    Driver driver,
    DriverCatalogData catalogData) {

  public DriverCatalogEntry {
    Objects.requireNonNull(catalogData);
  }

  /** Entries without catalog metadata, including legacy imports and USER drivers. */
  public DriverCatalogEntry(DriverId id, DriverSource source, Driver driver) {
    this(id, source, driver, DriverCatalogData.empty());
  }

  public boolean editable() {
    return source == DriverSource.USER;
  }
}
