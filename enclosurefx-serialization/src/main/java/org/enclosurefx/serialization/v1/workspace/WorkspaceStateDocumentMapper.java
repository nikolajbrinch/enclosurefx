package org.enclosurefx.serialization.v1.workspace;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import org.enclosurefx.workspace.graph.DesignColourSlot;
import org.enclosurefx.workspace.graph.DesignLineStyle;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.graph.GraphType;
import org.enclosurefx.workspace.graph.GraphMatrix;
import org.enclosurefx.workspace.WorkspaceState;

public final class WorkspaceStateDocumentMapper {

  private final WindowBoundsDocumentMapper windowBoundsMapper = new WindowBoundsDocumentMapper();

  public WorkspaceStateDocument toDocument(WorkspaceState state) {
    if (state == null) {
      return null;
    }

    return new WorkspaceStateDocument(windowBoundsMapper.toDocument(state.windowBounds()),
        state.graphTypes().stream().map(type -> type.name().toLowerCase()).toList(),
        state.activeDesignId() == null ? null : state.activeDesignId().value().toString(),
        state.checkedDesignIds().stream().map(id -> id.value().toString()).sorted().toList(),
        toDocumentColours(state.designColours()), toDocumentStyles(state.designLineStyles()),
        state.graphMatrix().name().toLowerCase(Locale.ROOT));
  }

  public WorkspaceState fromDocument(WorkspaceStateDocument document) {
    if (document == null) {
      return WorkspaceState.defaults();
    }

    var graphTypes = readGraphTypes(document.graphTypes());

    return new WorkspaceState(windowBoundsMapper.fromDocument(document.windowBounds()), graphTypes,
        readId(document.activeDesignId()), readIds(document.checkedDesignIds()),
        readColours(document.designColours()), readStyles(document.designLineStyles()),
        readGraphMatrix(document.graphMatrix()));
  }

  private Map<String, Object> toDocumentStyles(Map<LoudspeakerDesignId, DesignLineStyle> styles) {
    var mapped = new java.util.TreeMap<String, Object>();
    styles.forEach((id, style) -> mapped.put(id.value().toString(),
        style.persistentId()));
    return mapped;
  }

  private Map<LoudspeakerDesignId, DesignLineStyle> readStyles(Map<String, Object> styles) {
    if (styles == null) return Map.of();
    var mapped = new HashMap<LoudspeakerDesignId, DesignLineStyle>();
    styles.forEach((key, value) -> {
      var id = readId(key);
      if (id != null && value != null) mapped.put(id, readStyle(value));
    });
    return Map.copyOf(mapped);
  }

  private DesignLineStyle readStyle(Object value) {
    if (value instanceof String text) {
      return DesignLineStyle.fromPersistentId(text);
    }
    if (value instanceof Number number) {
      int index = legacyIndex(number, DesignLineStyle.DEFAULT_PALETTE.size());
      return DesignLineStyle.DEFAULT_PALETTE.get(index);
    }
    throw new IllegalArgumentException("Unknown line style: " + value);
  }

  private Map<String, Object> toDocumentColours(Map<LoudspeakerDesignId, DesignColourSlot> colours) {
    var mapped = new java.util.TreeMap<String, Object>();
    colours.forEach((id, colour) -> mapped.put(id.value().toString(), colour.persistentId()));
    return mapped;
  }

  private Map<LoudspeakerDesignId, DesignColourSlot> readColours(Map<String, Object> colours) {
    if (colours == null) return Map.of();
    var mapped = new HashMap<LoudspeakerDesignId, DesignColourSlot>();
    colours.forEach((key, value) -> {
      var id = readId(key);
      if (id != null && value != null) mapped.put(id, readColour(value));
    });
    return Map.copyOf(mapped);
  }

  private DesignColourSlot readColour(Object value) {
    if (value instanceof String text) {
      return DesignColourSlot.fromPersistentId(text);
    }
    if (value instanceof Number number) {
      return DesignColourSlot.fromLegacyIndex(legacyIndex(number, DesignColourSlot.values().length));
    }
    throw new IllegalArgumentException("Unknown colour slot: " + value);
  }

  private static int legacyIndex(Number number, int size) {
    long index = number.longValue();
    if (index < 0 || index >= size || number.doubleValue() != index) {
      throw new IllegalArgumentException("Invalid legacy palette index: " + number);
    }
    return (int) index;
  }

  private LoudspeakerDesignId readId(String value) {
    if (value == null || value.isBlank()) return null;
    try {
      return new LoudspeakerDesignId(UUID.fromString(value));
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  private Set<LoudspeakerDesignId> readIds(List<String> values) {
    if (values == null) return Set.of();
    return values.stream().map(this::readId).filter(java.util.Objects::nonNull)
        .collect(Collectors.toUnmodifiableSet());
  }

  private GraphMatrix readGraphMatrix(String value) {
    if (value == null || value.isBlank()) return GraphMatrix.THREE_BY_TWO;
    return GraphMatrix.valueOf(value.toUpperCase(Locale.ROOT));
  }

  private List<GraphType> readGraphTypes(List<String> values) {
    if (values == null || (values.size() != 6 && values.size() != 8)) {
      return WorkspaceState.defaults().graphTypes();
    }

    try {
      return values.stream().map(type -> GraphType.valueOf(type.toUpperCase())).toList();
    } catch (IllegalArgumentException | NullPointerException e) {
      return WorkspaceState.defaults().graphTypes();
    }
  }
}
