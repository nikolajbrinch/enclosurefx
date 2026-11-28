package org.enclosurefx.persistence.v1.documents.parameter;

import org.enclosurefx.persistence.v1.documents.math.ValueDocument;

public record ParameterDocument(
    ValueDocument value,
    ParameterOriginDocument origin
) {

}
