package org.enclosurefx.serialization.v1.port;

import org.enclosurefx.model.codec.v1.math.ValueDocument;

public record UserDefinedTerminationDocument(
    ValueDocument endCorrectionCoefficient
) implements PortInletTerminationDocument,
    PortOutletTerminationDocument {

}
