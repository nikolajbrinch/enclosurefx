package org.enclosurefx.driver.io.bundle.v1.math;

public record SubtractionDocument(
    ValueDocument left,
    ValueDocument right) implements ValueDocument {

}
