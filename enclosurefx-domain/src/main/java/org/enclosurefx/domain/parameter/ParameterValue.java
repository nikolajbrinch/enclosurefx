package org.enclosurefx.domain.parameter;

import java.util.Optional;
import java.util.function.Function;

public sealed interface ParameterValue<T>
    permits SuppliedValue, CalculatedValue, MissingValue {

  T value();

  Optional<T> optional();

  default boolean hasValue() {
    return value() != null;
  }

  <R> ParameterValue<R> map(Function<? super T, ? extends R> mapper);
}
