package org.enclosurefx.serialization.v1.math;

public record SubtractionDocument(
    ValueDocument left,
    ValueDocument right) implements ValueDocument {

}
