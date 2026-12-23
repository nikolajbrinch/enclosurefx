package org.enclosurefx.serialization.v1.quantity;

import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Value;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.mapstruct.Mapper;

@Mapper(uses = ValueDocumentMapper.class)
public interface VolumeMapper {

  default Value map(Volume volume) {
    return volume.cubicMetres();
  }

  default Volume map(Value value) {
    return new Volume(value);
  }
}
