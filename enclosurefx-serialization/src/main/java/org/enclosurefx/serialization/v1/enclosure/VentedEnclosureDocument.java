package org.enclosurefx.serialization.v1.enclosure;


import org.enclosurefx.serialization.v1.math.ValueDocument;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocument;
import org.enclosurefx.serialization.v1.port.PortDocument;

public record VentedEnclosureDocument(
    ParameterValueDocument<ValueDocument> netVolume,
    EnclosureLossesDocument losses,
    ParameterValueDocument<ValueDocument> tuning,
    PortDocument port,
    ParameterValueDocument<ValueDocument> qp
) implements EnclosureDocument {

}
