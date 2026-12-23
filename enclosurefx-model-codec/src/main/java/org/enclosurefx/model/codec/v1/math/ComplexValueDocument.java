package org.enclosurefx.model.codec.v1.math;

public record ComplexValueDocument(ValueDocument real, ValueDocument imaginary) implements ValueDocument {

}
