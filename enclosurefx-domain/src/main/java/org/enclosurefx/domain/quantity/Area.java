package org.enclosurefx.domain.quantity;

import java.util.Objects;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public record Area(Value squareMetres) {

  public Area {
    Objects.requireNonNull(squareMetres);
  }

  public static Area squareMetres(String value) {
    return squareMetres(
        Values.decimal(value)
    );
  }

  public static Area squareMetres(Value value) {
    return new Area(value);
  }

  public static Area squareCentimetres(String value) {
    return squareMetres(
        Values.decimal(value)
            .divide(10_000)
    );
  }

  public static Area rectangle(
      Length length,
      Length height
  ) {
    return squareMetres(
        length.metres()
            .multiply(height.metres())
    );
  }

  public static Area circle(Length diameter) {
    var radius = diameter.metres()
        .divide(2);

    return squareMetres(
        Values.PI
            .multiply(radius.pow(2))
    );
  }

  public Value squareCentimetres() {
    return squareMetres.multiply(10_000);
  }
}
