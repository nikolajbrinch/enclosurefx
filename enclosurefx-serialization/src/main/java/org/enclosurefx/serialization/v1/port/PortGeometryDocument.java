package org.enclosurefx.serialization.v1.port;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(
        value = RectangularPortGeometryDocument.class,
        name = "rectangular"
    ),
    @JsonSubTypes.Type(
        value = CircularPortGeometryDocument.class,
        name = "circular"
    )
})
public sealed interface PortGeometryDocument
    permits RectangularPortGeometryDocument,
    CircularPortGeometryDocument {

}
