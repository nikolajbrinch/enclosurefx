package org.enclosurefx.model.codec.v1.math;

public record PowerDocument(
    ValueDocument base,
    ValueDocument exponent) implements ValueDocument {

}
