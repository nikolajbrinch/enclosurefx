package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record VolumeVelocity(Value cubicMetresPerSecond) {

  public VolumeVelocity {
    Objects.requireNonNull(cubicMetresPerSecond);
  }

  public static VolumeVelocity cubicMetresPerSecond(String value) {
    return cubicMetresPerSecond(Values.decimal(value));
  }

  public static VolumeVelocity cubicMetresPerSecond(Value value) {
    return new VolumeVelocity(value);
  }
}
