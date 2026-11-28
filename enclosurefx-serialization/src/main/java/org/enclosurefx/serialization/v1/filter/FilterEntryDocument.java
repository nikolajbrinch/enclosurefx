package org.enclosurefx.serialization.v1.filter;

import java.util.UUID;

public record FilterEntryDocument(
    UUID id,
    FilterDocument filter,
    boolean enabled
) {
}
