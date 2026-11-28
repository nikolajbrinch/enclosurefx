package org.enclosurefx.serialization.v1.catalog;

import java.util.List;

public record BundledDriverCatalogDocument(
    String format,
    int version,
    List<DriverCatalogEntryDocument> drivers
) {

}
