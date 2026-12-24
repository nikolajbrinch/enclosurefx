package org.enclosurefx.driver.persistence.v1.documents.math;

public record LogDocument(
    ValueDocument argument,
    ValueDocument base
) implements ValueDocument {

}
