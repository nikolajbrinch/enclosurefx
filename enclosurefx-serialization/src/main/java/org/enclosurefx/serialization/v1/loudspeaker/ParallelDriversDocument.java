package org.enclosurefx.serialization.v1.loudspeaker;

public record ParallelDriversDocument(int count, DriverConfigurationDocument configuration) implements DriverConfigurationDocument {

}
