package org.enclosurefx.driver.io.bundle.v1.parameters;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(
        value = SuppliedValueDocument.class,
        name = "supplied"
    ),
    @JsonSubTypes.Type(
        value = CalculatedValueDocument.class,
        name = "calculated"
    ),
    @JsonSubTypes.Type(
        value = MissingValueDocument.class,
        name = "missing"
    )
})
public sealed interface ParameterValueDocument<T>
    permits SuppliedValueDocument,
    CalculatedValueDocument,
    MissingValueDocument {

}
