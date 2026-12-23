package org.enclosurefx.driver.io.bundle.v1;


import java.util.UUID;
import org.enclosurefx.driver.io.bundle.v1.driver.DriverDocument;

public record DriverCatalogEntryDocument(
    UUID id,
    String source,
    DriverDocument driver
) {

}
