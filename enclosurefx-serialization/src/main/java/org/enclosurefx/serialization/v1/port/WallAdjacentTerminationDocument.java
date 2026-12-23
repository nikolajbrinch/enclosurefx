package org.enclosurefx.serialization.v1.port;

import org.enclosurefx.serialization.v1.math.ValueDocument;

public record WallAdjacentTerminationDocument(
    int wallCount,
    ValueDocument endCorrectionCoefficient
) implements PortInletTerminationDocument {

}
