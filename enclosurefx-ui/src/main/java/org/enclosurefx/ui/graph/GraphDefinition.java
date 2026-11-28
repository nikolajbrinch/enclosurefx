package org.enclosurefx.ui.graph;

import java.util.function.Supplier;
import org.enclosurefx.workspace.graph.GraphType;

public record GraphDefinition(
    GraphType type,
    String title,
    Supplier<? extends AbstractGraph> graphFactory,
    AbstractGraphProvider<?, ?, ?> provider
) {
}
