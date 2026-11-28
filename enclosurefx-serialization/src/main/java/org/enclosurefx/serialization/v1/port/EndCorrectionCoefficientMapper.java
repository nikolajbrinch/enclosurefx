package org.enclosurefx.serialization.v1.port;

import org.enclosurefx.domain.port.EndCorrectionCoefficient;
import org.enclosurefx.math.Value;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.mapstruct.Mapper;

@Mapper(uses = ValueDocumentMapper.class)
public interface EndCorrectionCoefficientMapper {

  default Value map(EndCorrectionCoefficient endCorrectionCoefficient) {
    return endCorrectionCoefficient.value();
  }

  default EndCorrectionCoefficient map(Value value) {
    return EndCorrectionCoefficient.of(value);
  }
}
