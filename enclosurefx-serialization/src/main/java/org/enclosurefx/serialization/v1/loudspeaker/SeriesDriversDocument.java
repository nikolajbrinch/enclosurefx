package org.enclosurefx.serialization.v1.loudspeaker;

public record SeriesDriversDocument(int count, DriverConfigurationDocument configuration) implements DriverConfigurationDocument {

}
