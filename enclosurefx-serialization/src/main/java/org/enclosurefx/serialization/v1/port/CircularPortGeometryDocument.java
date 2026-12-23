package org.enclosurefx.serialization.v1.port;

import org.enclosurefx.model.codec.v1.math.ValueDocument;
import org.enclosurefx.model.codec.v1.parameters.ParameterValueDocument;

public record CircularPortGeometryDocument(ParameterValueDocument<ValueDocument> diameter
) implements PortGeometryDocument {

}
