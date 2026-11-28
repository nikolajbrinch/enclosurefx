package org.enclosurefx.serialization.v1.port;

import org.enclosurefx.serialization.v1.math.ValueDocument;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocument;

public record FlaredTerminationDocument(
    ParameterValueDocument<ValueDocument> flareRadius,
    ValueDocument endCorrectionCoefficient
) implements PortInletTerminationDocument,
    PortOutletTerminationDocument {

}
