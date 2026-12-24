package org.enclosurefx.driver.persistence.v1.documents.parameter;

import org.enclosurefx.driver.persistence.v1.documents.math.ValueDocument;

public record ParameterDocument(
    ValueDocument value,
    ParameterOriginDocument origin
) {

}
