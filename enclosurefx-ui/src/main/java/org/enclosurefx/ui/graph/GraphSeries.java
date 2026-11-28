package org.enclosurefx.ui.graph;

import java.util.List;
import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;

public record GraphSeries(LoudspeakerDesignId designId, String name, List<GraphPoint> points) {

  public GraphSeries(String name, List<GraphPoint> points) {
    this(null, name, points);
  }

  public GraphSeries {
    Objects.requireNonNull(name);
    points = List.copyOf(points);
  }
}
