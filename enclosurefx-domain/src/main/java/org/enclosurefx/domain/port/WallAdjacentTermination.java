package org.enclosurefx.domain.port;

import java.util.Objects;

public record WallAdjacentTermination(
    int wallCount, EndCorrectionCoefficient endCorrectionCoefficient
) implements PortInletTermination {

  public WallAdjacentTermination {
    if (wallCount < 1 || wallCount > 3) {
      throw new IllegalArgumentException(
          "Wall count must be between 1 and 3"
      );
    }
    Objects.requireNonNull(endCorrectionCoefficient, "endCorrectionCoefficient must not be null");
  }

}
