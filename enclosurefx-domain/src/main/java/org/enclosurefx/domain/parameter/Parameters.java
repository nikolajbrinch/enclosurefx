package org.enclosurefx.domain.parameter;

public final class Parameters {

  private Parameters() {
  }

  public static <T> ParameterValue<T> supplied(T value) {
    return new SuppliedValue<>(value);
  }

  public static <T> ParameterValue<T> calculated(T value) {
    return new CalculatedValue<>(value);
  }

  public static <T> ParameterValue<T> missing() {
    return new MissingValue<>();
  }
}
