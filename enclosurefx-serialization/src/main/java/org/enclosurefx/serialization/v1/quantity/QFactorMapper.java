package org.enclosurefx.serialization.v1.quantity;

import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.math.Value;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.mapstruct.Mapper;

@Mapper(uses = ValueDocumentMapper.class)
public interface QFactorMapper {

  default Value map(QFactor qFactor) {
    return qFactor.value();
  }

  default QFactor map(Value value) {
    return QFactor.of(value);
  }
}
