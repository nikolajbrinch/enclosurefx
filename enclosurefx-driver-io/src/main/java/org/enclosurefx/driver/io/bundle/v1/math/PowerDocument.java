package org.enclosurefx.driver.io.bundle.v1.math;

public record PowerDocument(
    ValueDocument base,
    ValueDocument exponent) implements ValueDocument {

}
