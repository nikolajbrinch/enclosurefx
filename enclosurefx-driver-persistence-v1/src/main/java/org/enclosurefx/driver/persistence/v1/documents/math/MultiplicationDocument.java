package org.enclosurefx.driver.persistence.v1.documents.math;

public record MultiplicationDocument(
    ValueDocument left,
    ValueDocument right
) implements ValueDocument {

}
