package org.enclosurefx.domain.parameter;

import java.util.Optional;
import java.util.function.Function;

public record CalculatedValue<T>(T value) implements ParameterValue<T> {

  @Override
  public Optional<T> optional() {
    return Optional.ofNullable(value());
  }

  public <R> ParameterValue<R> map(Function<? super T, ? extends R> mapper) {
    return optional()
        .<ParameterValue<R>>map(value ->
            new CalculatedValue<>(mapper.apply(value))
        )
        .orElseGet(MissingValue::new);
  }
}
