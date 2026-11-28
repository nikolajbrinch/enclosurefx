package org.enclosurefx.workspace;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import java.util.Objects;
import org.enclosurefx.workspace.graph.GraphType;
import org.enclosurefx.workspace.graph.GraphMatrix;
import org.enclosurefx.workspace.graph.DesignColourPalette;
import org.enclosurefx.workspace.graph.DesignColourSlot;
import org.enclosurefx.workspace.graph.DesignLineStyle;

public record WorkspaceState(
    WindowBounds windowBounds,
    List<GraphType> graphTypes,
    LoudspeakerDesignId activeDesignId,
    Set<LoudspeakerDesignId> checkedDesignIds,
    Map<LoudspeakerDesignId, DesignColourSlot> designColours,
    Map<LoudspeakerDesignId, DesignLineStyle> designLineStyles,
    GraphMatrix graphMatrix
) {

  private static final List<GraphType> DEFAULT_GRAPHS = List.of(
      GraphType.RESPONSE,
      GraphType.EXCURSION,
      GraphType.SPL,
      GraphType.IMPEDANCE,
      GraphType.GROUP_DELAY,
      GraphType.PORT_VELOCITY,
      GraphType.CURRENT,
      GraphType.POWER
  );

  public WorkspaceState {
    checkedDesignIds = Set.copyOf(Objects.requireNonNull(checkedDesignIds));
    designColours = Map.copyOf(Objects.requireNonNullElse(designColours, Map.of()));
    designLineStyles = Map.copyOf(Objects.requireNonNullElse(designLineStyles, Map.of()));
    graphTypes = List.copyOf(Objects.requireNonNull(graphTypes));
    graphMatrix = Objects.requireNonNullElse(graphMatrix, GraphMatrix.THREE_BY_TWO);
    if (graphTypes.size() == 6) {
      var extended = new java.util.ArrayList<>(graphTypes);
      extended.addAll(DEFAULT_GRAPHS.subList(6, 8));
      graphTypes = List.copyOf(extended);
    }
    if (graphTypes.size() != DEFAULT_GRAPHS.size()) {
      throw new IllegalArgumentException(
          "Expected eight graph slots");
    }
  }

  public WorkspaceState(WindowBounds windowBounds, List<GraphType> graphTypes,
      LoudspeakerDesignId activeDesignId, Set<LoudspeakerDesignId> checkedDesignIds,
      Map<LoudspeakerDesignId, DesignColourSlot> designColours,
      Map<LoudspeakerDesignId, DesignLineStyle> designLineStyles) {
    this(windowBounds, graphTypes, activeDesignId, checkedDesignIds,
        designColours, designLineStyles, GraphMatrix.THREE_BY_TWO);
  }

  public WorkspaceState(WindowBounds windowBounds, List<GraphType> graphTypes,
      LoudspeakerDesignId activeDesignId, Set<LoudspeakerDesignId> checkedDesignIds) {
    this(windowBounds, graphTypes, activeDesignId, checkedDesignIds, Map.of(), Map.of());
  }

  public WorkspaceState(WindowBounds windowBounds, List<GraphType> graphTypes,
      LoudspeakerDesignId activeDesignId, Set<LoudspeakerDesignId> checkedDesignIds,
      Map<LoudspeakerDesignId, DesignColourSlot> designColours) {
    this(windowBounds, graphTypes, activeDesignId, checkedDesignIds, designColours, Map.of());
  }

  public DesignLineStyle lineStyleFor(LoudspeakerDesignId id) {
    return designLineStyles.getOrDefault(Objects.requireNonNull(id), DesignLineStyle.SOLID);
  }

  public WorkspaceState withDesignLineStyle(LoudspeakerDesignId id, DesignLineStyle style) {
    Objects.requireNonNull(id);
    Objects.requireNonNull(style);
    if (style == lineStyleFor(id)) return this;
    var updated = new HashMap<>(designLineStyles);
    updated.put(id, style);
    return new WorkspaceState(windowBounds, graphTypes, activeDesignId, checkedDesignIds, designColours, updated, graphMatrix);
  }

  public DesignColourSlot colourSlotFor(LoudspeakerDesignId id) {
    return designColours.getOrDefault(Objects.requireNonNull(id),
        DesignColourSlot.atPalettePosition(DesignColourPalette.defaultIndex(id)));
  }

  public WorkspaceState withDesignColour(LoudspeakerDesignId id, DesignColourSlot slot) {
    Objects.requireNonNull(id);
    Objects.requireNonNull(slot);
    if (slot == colourSlotFor(id)) return this;
    var updated = new HashMap<>(designColours);
    updated.put(id, slot);
    return new WorkspaceState(windowBounds, graphTypes, activeDesignId, checkedDesignIds, updated, designLineStyles, graphMatrix);
  }

  public WorkspaceState withoutDesignColour(LoudspeakerDesignId id) {
    if (!designColours.containsKey(id)) return this;
    var updated = new HashMap<>(designColours);
    updated.remove(id);
    return new WorkspaceState(windowBounds, graphTypes, activeDesignId, checkedDesignIds, updated, designLineStyles, graphMatrix);
  }

  public WorkspaceState withoutDesignAppearance(LoudspeakerDesignId id) {
    var colours = new HashMap<>(designColours);
    var styles = new HashMap<>(designLineStyles);
    if (colours.remove(id) == null && styles.remove(id) == null) return this;
    styles.remove(id);
    return new WorkspaceState(windowBounds, graphTypes, activeDesignId, checkedDesignIds, colours, styles, graphMatrix);
  }

  public static WorkspaceState defaults() {
    return new WorkspaceState(null, DEFAULT_GRAPHS, null, Set.of(), Map.of(), Map.of(), GraphMatrix.THREE_BY_TWO);
  }

  public WorkspaceState withWindowBounds(WindowBounds windowBounds) {
    return new WorkspaceState(windowBounds, graphTypes, activeDesignId, checkedDesignIds, designColours, designLineStyles, graphMatrix);
  }

  public WorkspaceState withGraphMatrix(GraphMatrix matrix) {
    return new WorkspaceState(windowBounds, graphTypes, activeDesignId, checkedDesignIds,
        designColours, designLineStyles, matrix);
  }

  public WorkspaceState withGraphType(int slotIndex, GraphType type) {
    Objects.requireNonNull(type);

    var updated = new java.util.ArrayList<>(graphTypes);
    updated.set(slotIndex, type);

    return new WorkspaceState(windowBounds, updated, activeDesignId, checkedDesignIds, designColours, designLineStyles, graphMatrix);
  }
  public WorkspaceState withDesignSelection(LoudspeakerDesignId activeId,
      Set<LoudspeakerDesignId> checkedIds) {
    return new WorkspaceState(windowBounds, graphTypes, activeId, checkedIds, designColours, designLineStyles, graphMatrix);
  }
}
