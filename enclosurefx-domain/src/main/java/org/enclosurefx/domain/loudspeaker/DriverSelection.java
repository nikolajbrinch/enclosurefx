package org.enclosurefx.domain.loudspeaker;

import org.enclosurefx.domain.driver.Driver;

/** A reference to the catalog entry and the physical snapshot used by this design.
 * The snapshot is independent of later catalog changes or removal of the entry.
 */
public record DriverSelection(
    DriverId catalogId,
    Driver driver
) {

}
