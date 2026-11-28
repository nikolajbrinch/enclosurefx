package org.enclosurefx.serialization.v1.port;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(
        value = FlaredTerminationDocument.class,
        name = "flared"
    ),
    @JsonSubTypes.Type(
        value = FlushTerminationDocument.class,
        name = "flush"
    ),
    @JsonSubTypes.Type(
        value = FreeTerminationDocument.class,
        name = "free"
    ),
    @JsonSubTypes.Type(
        value = UserDefinedTerminationDocument.class,
        name = "userDefined"
    ),
    @JsonSubTypes.Type(
        value = WallAdjacentTerminationDocument.class,
        name = "wallAdjacent"
    )
})
public sealed interface PortInletTerminationDocument
    extends PortTerminationDocument
    permits FlaredTerminationDocument,
    FlushTerminationDocument,
    FreeTerminationDocument,
    UserDefinedTerminationDocument,
    WallAdjacentTerminationDocument {

}
