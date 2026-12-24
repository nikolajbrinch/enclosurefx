package org.enclosurefx.serialization.v1.catalog;

import java.util.UUID;
import org.enclosurefx.serialization.v1.driver.DriverDocument;

public record DriverCatalogEntryDocument(
    UUID id,
    String source,
    DriverDocument driver,
    DriverCatalogDataDocument catalogData
) {

  public DriverCatalogEntryDocument(UUID id, String source, DriverDocument driver) {
    this(id, source, driver, null);
  }
}
