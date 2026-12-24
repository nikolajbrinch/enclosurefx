package org.enclosurefx.driver.persistence.v1.documents.math;

public record RationalDocument(
    String numerator,
    String denominator
) implements ValueDocument {

}
