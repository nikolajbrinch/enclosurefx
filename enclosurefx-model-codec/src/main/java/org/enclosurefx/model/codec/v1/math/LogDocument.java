package org.enclosurefx.model.codec.v1.math;

public record LogDocument(
    ValueDocument argument,
    ValueDocument base) implements ValueDocument {

}
