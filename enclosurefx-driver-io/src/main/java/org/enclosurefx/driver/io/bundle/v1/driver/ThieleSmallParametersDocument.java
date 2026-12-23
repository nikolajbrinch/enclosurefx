package org.enclosurefx.driver.io.bundle.v1.driver;

import org.enclosurefx.driver.io.bundle.v1.math.ValueDocument;
import org.enclosurefx.driver.io.bundle.v1.parameters.ParameterValueDocument;

public record ThieleSmallParametersDocument(
    ParameterValueDocument<ValueDocument> fs,
    ParameterValueDocument<ValueDocument> qes,
    ParameterValueDocument<ValueDocument> qms,
    ParameterValueDocument<ValueDocument> qts,
    ParameterValueDocument<ValueDocument> vas,
    ParameterValueDocument<ValueDocument> re,
    ParameterValueDocument<ValueDocument> le,
    ParameterValueDocument<ValueDocument> sd,
    ParameterValueDocument<ValueDocument> mms,
    ParameterValueDocument<ValueDocument> cms,
    ParameterValueDocument<ValueDocument> bl,
    ParameterValueDocument<ValueDocument> rms
) {

}
