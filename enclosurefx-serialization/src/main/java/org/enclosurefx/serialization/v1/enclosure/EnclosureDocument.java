package org.enclosurefx.serialization.v1.enclosure;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(
        value = SealedEnclosureDocument.class,
        name = "sealed"
    ),
    @JsonSubTypes.Type(
        value = VentedEnclosureDocument.class,
        name = "vented"
    )
})
public sealed interface EnclosureDocument
    permits SealedEnclosureDocument,
    VentedEnclosureDocument {

}
