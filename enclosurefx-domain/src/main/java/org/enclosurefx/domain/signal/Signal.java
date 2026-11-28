package org.enclosurefx.domain.signal;

import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Voltage;

public record Signal(ParameterValue<Voltage> voltage) {

  public Signal withVoltage(ParameterValue<Voltage> voltage) {
    return new Signal(voltage);
  }
}
