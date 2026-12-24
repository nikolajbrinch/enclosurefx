package org.enclosurefx.driver.persistence.v1.documents.math;

public record DivisionDocument(
    ValueDocument numerator,
    ValueDocument denominator
) implements ValueDocument {

}
