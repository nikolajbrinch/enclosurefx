package org.enclosurefx.serialization.v1.math;

public record PowerDocument(
    ValueDocument base,
    ValueDocument exponent) implements ValueDocument {

}
