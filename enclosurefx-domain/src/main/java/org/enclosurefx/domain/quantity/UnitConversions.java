package org.enclosurefx.domain.quantity;

import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public final class UnitConversions {

  public static final Value METRES_PER_INCH = Values.decimal("0.0254");

  public static final Value METRES_PER_MILLIMETRE = Values.decimal("0.001");

  public static final Value CUBIC_METRES_PER_LITRE = Values.decimal("0.001");

  public static final Value SQUARE_METRES_PER_SQUARE_CENTIMETRE = Values.decimal("0.0001");

  public static final Value KILOGRAMS_PER_GRAM = Values.decimal("0.001");

  public static final Value HENRIES_PER_MILLIHENRY = Values.decimal("0.001");

  private UnitConversions() {
  }
}
