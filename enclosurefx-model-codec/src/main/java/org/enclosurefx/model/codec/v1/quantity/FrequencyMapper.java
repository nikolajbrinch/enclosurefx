package org.enclosurefx.model.codec.v1.quantity;

import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.Value;
import org.enclosurefx.model.codec.v1.math.ValueDocumentMapper;
import org.mapstruct.Mapper;

@Mapper(uses = ValueDocumentMapper.class)
public interface FrequencyMapper {

  default Value map(Frequency frequency) {
    return frequency.hertz();
  }

  default Frequency map(Value value) {
    return Frequency.hertz(value);
  }
}
