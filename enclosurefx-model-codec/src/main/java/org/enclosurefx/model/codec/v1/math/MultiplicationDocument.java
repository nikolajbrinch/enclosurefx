package org.enclosurefx.model.codec.v1.math;

public record MultiplicationDocument(
    ValueDocument left,
    ValueDocument right) implements ValueDocument {

}
