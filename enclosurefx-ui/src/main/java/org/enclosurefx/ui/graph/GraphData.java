package org.enclosurefx.ui.graph;

import java.util.List;

public record GraphData(
    List<GraphSeries> series,
    List<GraphMarker> markers,
    List<GraphReferenceLine> referenceLines,
    GraphMetrics metrics) {

}
