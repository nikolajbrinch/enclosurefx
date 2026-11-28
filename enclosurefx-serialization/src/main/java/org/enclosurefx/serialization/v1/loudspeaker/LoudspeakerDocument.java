package org.enclosurefx.serialization.v1.loudspeaker;

import org.enclosurefx.serialization.v1.driver.DriverSelectionDocument;
import org.enclosurefx.serialization.v1.enclosure.EnclosureDocument;
import org.jspecify.annotations.Nullable;

public record LoudspeakerDocument(
    String name,
    EnclosureDocument enclosure,
    @Nullable DriverSelectionDocument driver,
    DriverConfigurationDocument driverConfiguration
) {

}
