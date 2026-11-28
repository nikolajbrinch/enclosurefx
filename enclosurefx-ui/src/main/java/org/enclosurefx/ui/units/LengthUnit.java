package org.enclosurefx.ui.units;

import java.util.Objects;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public enum LengthUnit implements Unit<Length> {

  MILLIMETRE("mm", Values.fraction(1, 1_000)),
  CENTIMETRE("cm", Values.fraction(1, 100)),
  METRE("m", Values.ONE),
  INCH("in", Values.fraction(254, 10_000));

  private final String symbol;
  private final Value metresPerUnit;

  LengthUnit(String symbol, Value metresPerUnit) {
    this.symbol = symbol;
    this.metresPerUnit = Objects.requireNonNull(metresPerUnit);
  }

  @Override
  public String symbol() {
    return symbol;
  }

  @Override
  public Length fromDisplay(Value value) {
    return Length.metres(Objects.requireNonNull(value).multiply(metresPerUnit));
  }

  @Override
  public Value toDisplay(Length quantity) {
    return Objects.requireNonNull(quantity).metres().divide(metresPerUnit);
  }
}
