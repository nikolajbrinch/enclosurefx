package org.enclosurefx.model.codec.v1.parameters;

public record SuppliedValueDocument<T>(T value) implements ParameterValueDocument<T> {

}
