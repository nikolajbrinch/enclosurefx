package org.enclosurefx.serialization.v1.filter;

import org.enclosurefx.serialization.v1.math.ValueDocument;

public record LinkwitzRileyFilterDocument(
    String pass,
    int order,
    ValueDocument cutoff) implements FilterDocument {

}
