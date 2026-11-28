package org.enclosurefx.serialization.v1.port;

import org.enclosurefx.serialization.v1.math.ValueDocument;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocument;

public record CircularPortGeometryDocument(ParameterValueDocument<ValueDocument> diameter
) implements PortGeometryDocument {

}
