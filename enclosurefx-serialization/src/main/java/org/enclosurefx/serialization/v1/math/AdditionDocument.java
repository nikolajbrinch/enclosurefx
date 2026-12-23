package org.enclosurefx.serialization.v1.math;

public record AdditionDocument(
    ValueDocument left,
    ValueDocument right) implements ValueDocument {

}
