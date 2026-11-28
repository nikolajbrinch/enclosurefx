package org.enclosurefx.serialization.v1.math;

public record MultiplicationDocument(
    ValueDocument left,
    ValueDocument right) implements ValueDocument {

}
