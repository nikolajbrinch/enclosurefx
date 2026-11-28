package org.enclosurefx.workspace.graph;

import java.util.List;
import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;

/** Stable palette values; actual choices belong to the workspace, not to the acoustic design. */
public final class DesignColourPalette {
  public static final List<String> COLOURS = List.of(
      "#0072B2", "#D55E00", "#009E73", "#CC79A7",
      "#E69F00", "#56B4E9", "#882255", "#117733",
      "#332288", "#88CCEE", "#44AA99", "#999933",
      "#AA4499", "#DDCC77", "#661100", "#CC6677");

  private DesignColourPalette() {}

  public static int defaultIndex(LoudspeakerDesignId id) {
    Objects.requireNonNull(id);
    // Preserve the original eight-slot default assignment for existing workspaces.
    // Newly available slots 8–15 are explicitly selectable.
    return Math.floorMod(id.value().hashCode(), 8);
  }


}
