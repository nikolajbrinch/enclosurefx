package org.enclosurefx.physics;

import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.Values;

public final class FrequencySweeps {

  public static final FrequencySweep AUDIO =
      new FrequencySweep(Frequency.hertz(Values.decimal("5")), Frequency.hertz(Values.decimal("20000")),
          24);

  private FrequencySweeps() {
  }
}
