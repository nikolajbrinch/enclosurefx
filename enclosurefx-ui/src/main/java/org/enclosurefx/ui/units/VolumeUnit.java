package org.enclosurefx.ui.units;

import java.util.Objects;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public enum VolumeUnit implements Unit<Volume> {

  CUBIC_CENTIMETRE("cm³", Values.fraction(1, 1_000_000)),
  LITRE("L", Values.fraction(1, 1_000)),
  CUBIC_METRE("m³", Values.ONE),
  CUBIC_INCH("in³", Values.fraction(16_387_064, 1_000_000_000_000L)),
  CUBIC_FOOT("ft³", Values.fraction(28_316_846_592L, 1_000_000_000_000L));

  private final String symbol;
  private final Value cubicMetresPerUnit;

  VolumeUnit(String symbol, Value cubicMetresPerUnit) {
    this.symbol = symbol;
    this.cubicMetresPerUnit = Objects.requireNonNull(cubicMetresPerUnit);
  }

  @Override
  public String symbol() {
    return symbol;
  }

  @Override
  public Volume fromDisplay(Value value) {
    return Volume.cubicMetres(Objects.requireNonNull(value).multiply(cubicMetresPerUnit));
  }

  @Override
  public Value toDisplay(Volume quantity) {
    return Objects.requireNonNull(quantity).cubicMetres().divide(cubicMetresPerUnit);
  }
}
