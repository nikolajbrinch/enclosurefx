package org.enclosurefx.serialization.v1.enclosure;

import org.enclosurefx.model.codec.v1.math.ValueDocument;
import org.enclosurefx.domain.enclosure.EnclosureLossMode;
import org.enclosurefx.model.codec.v1.parameters.ParameterValueDocument;

public record EnclosureLossesDocument(
    ParameterValueDocument<ValueDocument> qa,
    ParameterValueDocument<ValueDocument> ql,
    ParameterValueDocument<ValueDocument> qb,
    EnclosureLossMode mode
) {

}
