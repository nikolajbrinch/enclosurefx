package org.enclosurefx.math;

import java.math.MathContext;
import java.math.RoundingMode;

public final class DecimalMath {

  public static final MathContext MC =
      new MathContext(20, RoundingMode.HALF_EVEN);

  private DecimalMath() {
  }
}
