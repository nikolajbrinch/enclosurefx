package org.enclosurefx.driver.io.bundle.v1.parameters;

public record SuppliedValueDocument<T>(T value) implements ParameterValueDocument<T> {

}
