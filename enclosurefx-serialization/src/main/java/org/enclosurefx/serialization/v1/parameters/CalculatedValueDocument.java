package org.enclosurefx.serialization.v1.parameters;

public record CalculatedValueDocument<T>(T value) implements ParameterValueDocument<T> {

}
