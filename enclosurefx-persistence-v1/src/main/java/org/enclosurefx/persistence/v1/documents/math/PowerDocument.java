package org.enclosurefx.persistence.v1.documents.math;

public record PowerDocument(
    ValueDocument base,
    ValueDocument exponent
) implements ValueDocument {

}
