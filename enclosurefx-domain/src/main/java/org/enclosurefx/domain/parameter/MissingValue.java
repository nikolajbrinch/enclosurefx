package org.enclosurefx.domain.parameter;

import java.util.Optional;
import java.util.function.Function;

public record MissingValue<T>()
    implements ParameterValue<T> {

  public T value() {
    return null;
  }

  @Override
  public Optional<T> optional() {
    return Optional.empty();
  }

  public <R> ParameterValue<R> map(Function<? super T, ? extends R> mapper) {
    return new MissingValue<>();
  }
}
