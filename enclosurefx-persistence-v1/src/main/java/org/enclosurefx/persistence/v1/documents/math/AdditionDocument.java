package org.enclosurefx.persistence.v1.documents.math;

public record AdditionDocument(
    ValueDocument left,
    ValueDocument right
) implements ValueDocument {

}
