package org.enclosurefx.serialization.v1.workspace;

import java.util.List;
import java.util.UUID;
import org.enclosurefx.serialization.v1.loudspeaker.LoudspeakerDesignDocument;

public record WorkspaceDocument(
    UUID id,
    String name,
    WorkspacePreferencesDocument preferences,
    WorkspaceStateDocument state,
    List<LoudspeakerDesignDocument> designs
) {

}
