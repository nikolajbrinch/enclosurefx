package org.enclosurefx.model.codec.v1.math;

public record DivisionDocument(
    ValueDocument left,
    ValueDocument right) implements ValueDocument {

}
