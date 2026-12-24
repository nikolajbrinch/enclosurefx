package org.enclosurefx.driver.persistence.v1.mappers.parameter;

import java.util.function.Function;
import org.enclosurefx.domain.parameter.CalculatedValue;
import org.enclosurefx.domain.parameter.MissingValue;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.math.Value;
import org.enclosurefx.driver.persistence.v1.documents.parameter.ParameterDocument;
import org.enclosurefx.driver.persistence.v1.documents.parameter.ParameterOriginDocument;
import org.enclosurefx.driver.persistence.v1.mappers.math.ValueDocumentMapper;

public final class ParameterDocumentMapper {

  private final ValueDocumentMapper valueMapper = new ValueDocumentMapper();

  public <T> ParameterDocument toDocument(ParameterValue<T> parameter, Function<T, Value> valueExtractor) {
    return switch (parameter) {
      case SuppliedValue<T> supplied ->
          new ParameterDocument(valueMapper.toDocument(valueExtractor.apply(supplied.value())), ParameterOriginDocument.SUPPLIED);
      case CalculatedValue<T> calculated ->
          new ParameterDocument(valueMapper.toDocument(valueExtractor.apply(calculated.value())), ParameterOriginDocument.CALCULATED);
      case MissingValue<T> ignored -> new ParameterDocument(null, ParameterOriginDocument.MISSING);
    };
  }

  public <T> ParameterValue<T> toDomain(ParameterDocument document, Function<Value, T> valueFactory) {
    return switch (document.origin()) {
      case SUPPLIED -> new SuppliedValue<>(valueFactory.apply(valueMapper.toDomain(document.value())));
      case CALCULATED -> new CalculatedValue<>(valueFactory.apply(valueMapper.toDomain(document.value())));
      case MISSING -> new MissingValue<>();
    };
  }
}
