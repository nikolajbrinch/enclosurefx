package org.enclosurefx.persistence.v1.documents.math;

public record ComplexValueDocument(ValueDocument real, ValueDocument imaginary) implements ValueDocument {

}
