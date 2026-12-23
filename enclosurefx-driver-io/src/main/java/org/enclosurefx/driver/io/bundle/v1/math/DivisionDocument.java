package org.enclosurefx.driver.io.bundle.v1.math;

public record DivisionDocument(
    ValueDocument left,
    ValueDocument right) implements ValueDocument {

}
