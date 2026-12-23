package org.enclosurefx.driver.io.bundle.v1.quantity;

import org.enclosurefx.domain.quantity.NominalImpedance;
import org.enclosurefx.math.Value;
import org.enclosurefx.driver.io.bundle.v1.math.ValueDocumentMapper;
import org.mapstruct.Mapper;

@Mapper(uses = ValueDocumentMapper.class)
public interface NominalImpedanceMapper {

  default Value map(NominalImpedance impedance) {
    return impedance.ohms();
  }

  default NominalImpedance map(Value value) {
    return NominalImpedance.ohms(value);
  }
}
