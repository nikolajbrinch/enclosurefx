package org.enclosurefx.serialization.v1.port;

import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.domain.port.PortGeometry;
import org.enclosurefx.domain.port.RectangularPortGeometry;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocumentMapper;
import org.enclosurefx.serialization.v1.quantity.LengthMapper;

public final class PortGeometryDocumentMapper {

  private final LengthMapper lengthMapper;
  private final ValueDocumentMapper valueDocumentMapper;
  private final ParameterValueDocumentMapper parameterValueDocumentMapper;

  public PortGeometryDocumentMapper(LengthMapper lengthMapper,
      ValueDocumentMapper valueDocumentMapper,
      ParameterValueDocumentMapper parameterValueDocumentMapper
  ) {
    this.lengthMapper = lengthMapper;
    this.valueDocumentMapper = valueDocumentMapper;
    this.parameterValueDocumentMapper = parameterValueDocumentMapper;
  }

  public PortGeometryDocument toDocument(
      PortGeometry geometry
  ) {
    return switch (geometry) {
      case RectangularPortGeometry rectangular -> new RectangularPortGeometryDocument(
          parameterValueDocumentMapper.toDocument(
              rectangular.width(),
              width -> valueDocumentMapper.toDocument(lengthMapper.map(width))
          ),
          parameterValueDocumentMapper.toDocument(
              rectangular.height(),
              height -> valueDocumentMapper.toDocument(lengthMapper.map(height))
          )
      );

      case CircularPortGeometry circular -> new CircularPortGeometryDocument(
          parameterValueDocumentMapper.toDocument(
              circular.diameter(),
              diameter -> valueDocumentMapper.toDocument(lengthMapper.map(diameter))
          )
      );
    };
  }

  public PortGeometry toDomain(
      PortGeometryDocument document
  ) {
    return switch (document) {
      case RectangularPortGeometryDocument rectangular -> new RectangularPortGeometry(
          parameterValueDocumentMapper.toDomain(
              rectangular.width(),
              valueDocument -> lengthMapper.map(valueDocumentMapper.toDomain(valueDocument))
          ),
          parameterValueDocumentMapper.toDomain(
              rectangular.height(),
              valueDocument -> lengthMapper.map(valueDocumentMapper.toDomain(valueDocument))
          )
      );

      case CircularPortGeometryDocument circular -> new CircularPortGeometry(
          parameterValueDocumentMapper.toDomain(
              circular.diameter(),
              valueDocument -> lengthMapper.map(valueDocumentMapper.toDomain(valueDocument))
          )
      );
    };
  }
}
