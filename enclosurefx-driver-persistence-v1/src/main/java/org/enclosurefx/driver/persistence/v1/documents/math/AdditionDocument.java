package org.enclosurefx.driver.persistence.v1.documents.math;

public record AdditionDocument(
    ValueDocument left,
    ValueDocument right
) implements ValueDocument {

}
