package org.enclosurefx.serialization.v1.math;

public record DivisionDocument(
    ValueDocument left,
    ValueDocument right) implements ValueDocument {

}
