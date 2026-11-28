package org.enclosurefx.domain.loudspeaker;

import org.enclosurefx.domain.driver.Driver;

public record DriverSelection(
    DriverId catalogId,
    Driver driver
) {

}
