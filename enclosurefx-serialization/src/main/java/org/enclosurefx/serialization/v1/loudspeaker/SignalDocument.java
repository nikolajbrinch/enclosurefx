package org.enclosurefx.serialization.v1.loudspeaker;

import org.enclosurefx.model.codec.v1.math.ValueDocument;
import org.enclosurefx.model.codec.v1.parameters.ParameterValueDocument;

public record SignalDocument(
    ParameterValueDocument<ValueDocument> voltage
) {

}
