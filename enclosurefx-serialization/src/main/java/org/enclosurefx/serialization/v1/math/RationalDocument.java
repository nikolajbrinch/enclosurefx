package org.enclosurefx.serialization.v1.math;

public record RationalDocument(
    String numerator,
    String denominator) implements ValueDocument {

}
