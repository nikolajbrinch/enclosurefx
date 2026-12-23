package org.enclosurefx.driver.io.bundle.v1.math;

public record LogDocument(
    ValueDocument argument,
    ValueDocument base) implements ValueDocument {

}
