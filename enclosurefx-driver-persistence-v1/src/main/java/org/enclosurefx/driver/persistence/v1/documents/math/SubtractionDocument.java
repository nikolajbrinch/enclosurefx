package org.enclosurefx.driver.persistence.v1.documents.math;

public record SubtractionDocument(
    ValueDocument left,
    ValueDocument right
) implements ValueDocument {

}
