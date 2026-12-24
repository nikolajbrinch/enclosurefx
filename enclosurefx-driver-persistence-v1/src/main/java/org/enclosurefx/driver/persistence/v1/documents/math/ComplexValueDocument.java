package org.enclosurefx.driver.persistence.v1.documents.math;

public record ComplexValueDocument(ValueDocument real, ValueDocument imaginary) implements ValueDocument {

}
