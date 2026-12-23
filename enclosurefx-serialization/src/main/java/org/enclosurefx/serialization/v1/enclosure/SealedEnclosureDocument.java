package org.enclosurefx.serialization.v1.enclosure;


import org.enclosurefx.serialization.v1.math.ValueDocument;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocument;

public record SealedEnclosureDocument(ParameterValueDocument<ValueDocument> netVolume,
                                      EnclosureLossesDocument losses) implements EnclosureDocument {

}
