package org.enclosurefx.model.codec.v1.math;

public record RationalDocument(
    String numerator,
    String denominator) implements ValueDocument {

}
