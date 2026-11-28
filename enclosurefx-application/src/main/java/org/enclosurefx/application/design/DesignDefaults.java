package org.enclosurefx.application.design;


import static org.enclosurefx.domain.parameter.Parameters.supplied;

import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.enclosure.QaLosses;
import org.enclosurefx.domain.enclosure.QlLosses;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.port.QpLosses;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.signal.Signal;

public final class DesignDefaults {

  private DesignDefaults() {
  }

  public static ParameterValue<QFactor> qa() {
    return supplied(QaLosses.LIGHT_FILL.qFactor());
  }

  public static ParameterValue<QFactor> ql() {
    return supplied(QlLosses.DEFAULT.qFactor());
  }

  public static ParameterValue<QFactor> qp() {
    return supplied(QpLosses.TYPICAL.qFactor());
  }

  public static EnclosureLosses enclosureLosses() {
    return new EnclosureLosses(qa(), ql());
  }

  public static ParameterValue<Voltage> signalVoltage() {
    return supplied(Voltage.volts("2.83"));
  }

  public static ParameterValue<Signal> signal() {
    return supplied(new Signal(signalVoltage()));
  }
}
