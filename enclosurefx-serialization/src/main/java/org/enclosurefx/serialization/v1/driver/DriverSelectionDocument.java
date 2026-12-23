package org.enclosurefx.serialization.v1.driver;

import java.util.UUID;
import org.enclosurefx.model.codec.v1.driver.DriverDocument;

public record DriverSelectionDocument(
    UUID catalogId,
    DriverDocument driver
) {

}
