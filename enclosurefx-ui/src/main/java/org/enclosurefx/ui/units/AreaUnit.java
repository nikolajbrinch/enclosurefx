package org.enclosurefx.ui.units;

import java.util.Objects;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public enum AreaUnit implements Unit<Area> {

  SQUARE_MILLIMETRE("mm²", Values.fraction(1, 1_000_000)),
  SQUARE_CENTIMETRE("cm²", Values.fraction(1, 10_000)),
  SQUARE_METRE("m²", Values.ONE),
  SQUARE_INCH("in²", Values.fraction(64_516, 100_000_000));

  private final String symbol;
  private final Value squareMetresPerUnit;

  AreaUnit(String symbol, Value squareMetresPerUnit) {
    this.symbol = symbol;
    this.squareMetresPerUnit = Objects.requireNonNull(squareMetresPerUnit);
  }

  @Override
  public String symbol() {
    return symbol;
  }

  @Override
  public Area fromDisplay(Value value) {
    return Area.squareMetres(Objects.requireNonNull(value).multiply(squareMetresPerUnit));
  }

  @Override
  public Value toDisplay(Area quantity) {
    return Objects.requireNonNull(quantity).squareMetres().divide(squareMetresPerUnit);
  }
}
