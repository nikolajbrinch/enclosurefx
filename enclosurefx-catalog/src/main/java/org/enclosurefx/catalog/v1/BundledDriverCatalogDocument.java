package org.enclosurefx.catalog.v1;

import java.util.List;

public record BundledDriverCatalogDocument(
    String format,
    int version,
    List<DriverCatalogEntryDocument> drivers
) {

}
