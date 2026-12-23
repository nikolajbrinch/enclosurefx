package org.enclosurefx.model.codec.v1.math;

public record AdditionDocument(
    ValueDocument left,
    ValueDocument right) implements ValueDocument {

}
