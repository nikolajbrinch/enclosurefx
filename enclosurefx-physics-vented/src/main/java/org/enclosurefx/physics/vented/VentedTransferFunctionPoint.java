package org.enclosurefx.physics.vented;

import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.physics.ResponsePoint;

public record VentedTransferFunctionPoint(Frequency frequency, ComplexValue response)
    implements ResponsePoint<ComplexValue> {

  @Override
  public ComplexValue value() {
    return response;
  }
}
