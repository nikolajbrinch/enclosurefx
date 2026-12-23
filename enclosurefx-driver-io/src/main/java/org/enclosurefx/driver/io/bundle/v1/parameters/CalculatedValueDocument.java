package org.enclosurefx.driver.io.bundle.v1.parameters;

public record CalculatedValueDocument<T>(T value) implements ParameterValueDocument<T> {

}
