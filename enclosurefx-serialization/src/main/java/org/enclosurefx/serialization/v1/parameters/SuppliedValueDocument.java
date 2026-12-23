package org.enclosurefx.serialization.v1.parameters;

public record SuppliedValueDocument<T>(T value) implements ParameterValueDocument<T> {

}
