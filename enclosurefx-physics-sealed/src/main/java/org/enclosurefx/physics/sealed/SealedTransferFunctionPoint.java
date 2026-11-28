package org.enclosurefx.physics.sealed;

import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.physics.ResponsePoint;

public record SealedTransferFunctionPoint(Frequency frequency, ComplexValue response)
    implements ResponsePoint<ComplexValue> {

  @Override
  public ComplexValue value() {
    return response;
  }
}
