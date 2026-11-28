package org.enclosurefx.serialization.v1.loudspeaker;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(
        value = SingleDriverDocument.class,
        name = "single"
    ),
    @JsonSubTypes.Type(
        value = SeriesDriversDocument.class,
        name = "series"
    ),
    @JsonSubTypes.Type(
        value = ParallelDriversDocument.class,
        name = "parallel"
    )
})
public sealed interface DriverConfigurationDocument
    permits SingleDriverDocument,
    SeriesDriversDocument,
    ParallelDriversDocument {

}
