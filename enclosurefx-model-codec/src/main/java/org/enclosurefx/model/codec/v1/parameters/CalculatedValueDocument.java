package org.enclosurefx.model.codec.v1.parameters;

public record CalculatedValueDocument<T>(T value) implements ParameterValueDocument<T> {

}
