package org.enclosurefx.serialization.v1.quantity;

import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.Value;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.mapstruct.Mapper;

@Mapper(uses = ValueDocumentMapper.class)
public interface VoltageMapper {

  default Value map(Voltage voltage) {
    return voltage.volts();
  }

  default Voltage map(Value value) {
    return new Voltage(value);
  }
}
