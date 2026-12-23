package org.enclosurefx.serialization.v1.filter;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(
        value = BesselFilterDocument.class,
        name = "butterworth-filter"
    ),
    @JsonSubTypes.Type(
        value = ButterworthFilterDocument.class,
        name = "butterworth-filter"
    ),
    @JsonSubTypes.Type(
        value = LinkwitzRileyFilterDocument.class,
        name = "linkwitz-riley-filter"
    )
})
public sealed interface FilterDocument
    permits BesselFilterDocument,
    ButterworthFilterDocument,
    LinkwitzRileyFilterDocument{

}
