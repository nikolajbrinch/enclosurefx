package org.enclosurefx.serialization.v1.port;

import org.enclosurefx.model.codec.v1.math.ValueDocument;

public record WallAdjacentTerminationDocument(
    int wallCount,
    ValueDocument endCorrectionCoefficient
) implements PortInletTerminationDocument {

}
