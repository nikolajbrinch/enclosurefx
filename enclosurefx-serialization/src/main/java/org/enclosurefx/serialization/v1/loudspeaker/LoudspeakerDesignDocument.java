package org.enclosurefx.serialization.v1.loudspeaker;

import java.util.List;
import java.util.UUID;
import org.enclosurefx.serialization.v1.filter.FilterEntryDocument;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocument;

public record LoudspeakerDesignDocument(
    UUID id,
    LoudspeakerDocument loudspeaker,
    ParameterValueDocument<SignalDocument> signal,
    List<FilterEntryDocument> filters
) {

}
