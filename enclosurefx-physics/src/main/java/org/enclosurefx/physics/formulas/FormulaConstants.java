package org.enclosurefx.physics.formulas;

import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public final class FormulaConstants {

  public static final Value TWO_PI = Values.TWO.multiply(Values.PI);

  public static final Value FOUR_PI = Values.of(4).multiply(Values.PI);

  private FormulaConstants() {
  }
}
