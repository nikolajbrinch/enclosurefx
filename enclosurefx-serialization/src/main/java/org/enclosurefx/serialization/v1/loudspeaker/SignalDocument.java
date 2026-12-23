package org.enclosurefx.serialization.v1.loudspeaker;

import org.enclosurefx.serialization.v1.math.ValueDocument;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocument;

public record SignalDocument(
    ParameterValueDocument<ValueDocument> voltage
) {

}
