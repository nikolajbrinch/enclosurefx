package org.enclosurefx.driver.io.bundle.v1.math;

public record AdditionDocument(
    ValueDocument left,
    ValueDocument right) implements ValueDocument {

}
