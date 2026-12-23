package org.enclosurefx.driver.io.bundle.v1.parameters;

import static org.enclosurefx.domain.parameter.Parameters.calculated;
import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;

import java.util.function.Function;
import org.enclosurefx.domain.parameter.CalculatedValue;
import org.enclosurefx.domain.parameter.MissingValue;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.parameter.SuppliedValue;

public final class ParameterValueDocumentMapper {

  public <T, D> ParameterValueDocument<D> toDocument(ParameterValue<T> parameter, Function<T, D> mapper) {
    return switch (parameter) {
      case SuppliedValue<T> supplied -> new SuppliedValueDocument<>(mapper.apply(supplied.value()));
      case CalculatedValue<T> calculated -> new CalculatedValueDocument<>(mapper.apply(calculated.value()));
      case MissingValue<T> ignored -> new MissingValueDocument<>();
    };
  }

  public <T, D> ParameterValue<T> toDomain(ParameterValueDocument<D> document, Function<D, T> mapper) {
    return switch (document) {
      case SuppliedValueDocument<D> supplied -> supplied(mapper.apply(supplied.value()));
      case CalculatedValueDocument<D> calculated -> calculated(mapper.apply(calculated.value()));
      case MissingValueDocument<D> ignored -> missing();
    };
  }
}
