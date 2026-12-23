package org.enclosurefx.driver.io.bundle.v1.quantity;

import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.math.Value;
import org.enclosurefx.driver.io.bundle.v1.math.ValueDocumentMapper;
import org.mapstruct.Mapper;

@Mapper(uses = ValueDocumentMapper.class)
public interface LengthMapper {

  default Value map(Length length) {
    return length.metres();
  }

  default Length map(Value value) {
    return Length.metres(value);
  }
}
