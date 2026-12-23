package org.enclosurefx.driver.io.bundle.v1.math;

public record MultiplicationDocument(
    ValueDocument left,
    ValueDocument right) implements ValueDocument {

}
