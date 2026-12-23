package org.enclosurefx.model.codec.v1.math;

public record SubtractionDocument(
    ValueDocument left,
    ValueDocument right) implements ValueDocument {

}
