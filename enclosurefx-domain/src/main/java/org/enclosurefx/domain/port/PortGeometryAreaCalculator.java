package org.enclosurefx.domain.port;

import java.util.Optional;
import org.enclosurefx.domain.quantity.Area;

public final class PortGeometryAreaCalculator {

  public Optional<Area> calculate(PortGeometry portGeometry) {
    return switch (portGeometry) {
      case CircularPortGeometry circular -> circular.diameter()
          .optional()
          .map(Area::circle);

      case RectangularPortGeometry rectangular -> rectangular.width()
          .optional()
          .flatMap(width ->
              rectangular.height().
                  optional()
                  .map(height ->
                      Area.rectangle(
                          width,
                          height
                      )
                  )
          );
    };
  }
}

