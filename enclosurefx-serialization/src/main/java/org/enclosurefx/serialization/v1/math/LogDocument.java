package org.enclosurefx.serialization.v1.math;

public record LogDocument(
    ValueDocument argument,
    ValueDocument base) implements ValueDocument {

}
