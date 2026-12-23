package org.enclosurefx.application.tools.importing;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;

import org.enclosurefx.domain.driver.DriverLimits;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Power;
import org.enclosurefx.math.Values;

public final class DriverLimitsResolver {

  private static ParameterValue<Length> length(String value) {
    if (value == null || value.isBlank()) {
      return missing();
    }

    return supplied(new Length(Values.decimal(value)));
  }

  private static ParameterValue<Power> power(String value) {
    if (value == null || value.isBlank()) {
      return missing();
    }

    return supplied(Power.watts(value));
  }

  public DriverLimits resolve(DriverRow row) {
    return new DriverLimits(length(row.xmaxMetres()), power(row.powerWatts()), missing()
    );
  }
}
