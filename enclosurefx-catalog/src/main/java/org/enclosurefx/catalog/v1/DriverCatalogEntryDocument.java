package org.enclosurefx.catalog.v1;


import java.util.UUID;
import org.enclosurefx.model.codec.v1.driver.DriverDocument;

public record DriverCatalogEntryDocument(
    UUID id,
    String source,
    DriverDocument driver
) {

}
