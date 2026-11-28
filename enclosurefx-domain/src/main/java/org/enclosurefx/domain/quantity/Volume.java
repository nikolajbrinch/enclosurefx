package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Volume(Value cubicMetres) {

  public Volume {
    Objects.requireNonNull(cubicMetres);
  }

  public static Volume cubicMetres(String value) {
    return new Volume(Values.decimal(value));
  }

  public static Volume litres(String value) {
    return cubicMetres(
        Values.decimal(value)
            .divide(1_000)
    );
  }

  public static Volume cubicMetres(Value value) {
    return new Volume(value);
  }

  public static Volume of(Area area, Length length) {
    return cubicMetres(
        area.squareMetres().multiply(
            length.metres()
        )
    );
  }

  public static Volume of(
      Length width,
      Length height,
      Length depth
  ) {
    return cubicMetres(
        width.metres()
            .multiply(height.metres())
            .multiply(depth.metres())
    );
  }

  public Value litres() {
    return cubicMetres.multiply(1_000);
  }

  public Value cubicCentimeters() {
    return cubicMetres.multiply(1_000_000);
  }

}
