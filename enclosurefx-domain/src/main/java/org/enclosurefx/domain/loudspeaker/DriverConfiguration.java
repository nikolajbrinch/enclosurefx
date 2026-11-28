package org.enclosurefx.domain.loudspeaker;

public sealed interface DriverConfiguration
    permits
    SingleDriver,
    SeriesDrivers,
    ParallelDrivers {

}
