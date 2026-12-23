package org.enclosurefx.serialization.v1.driver;

import java.util.UUID;

public record DriverSelectionDocument(
    UUID catalogId,
    DriverDocument driver
) {

}
