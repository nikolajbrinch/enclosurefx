package org.enclosurefx.workspace;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;

public final class Workspace {

  private final WorkspaceId id;
  private final List<LoudspeakerDesign> designs;
  private final WorkspacePreferences preferences;
  private final WorkspaceState state;
  private String name;

  public Workspace(
      WorkspaceId id,
      String name,
      WorkspacePreferences preferences,
      WorkspaceState state,
      List<LoudspeakerDesign> designs
  ) {
    this.id = Objects.requireNonNull(id);
    this.name = Objects.requireNonNull(name);
    this.preferences = Objects.requireNonNull(preferences);
    this.state = Objects.requireNonNull(state);
    this.designs = new ArrayList<>(designs);
  }

  public static Workspace create(String name) {
    return new Workspace(
        WorkspaceId.create(),
        name,
        WorkspacePreferences.defaults(),
        WorkspaceState.defaults(),
        List.of()
    );
  }

  public WorkspaceId id() {
    return id;
  }

  public String name() {
    return name;
  }

  public void rename(String name) {
    this.name = Objects.requireNonNull(name);
  }

  public List<LoudspeakerDesign> designs() {
    return List.copyOf(designs);
  }

  public WorkspacePreferences preferences() {
    return preferences;
  }

  public WorkspaceState state() {
    return state;
  }

  public void addDesign(LoudspeakerDesign design) {
    designs.add(Objects.requireNonNull(design));
  }

  public void removeDesign(LoudspeakerDesignId id) {
    designs.removeIf(d -> d.id().equals(id));
  }

  public void replaceDesign(LoudspeakerDesign updatedDesign) {
    Objects.requireNonNull(updatedDesign);

    for (var i = 0; i < designs.size(); i++) {
      if (designs.get(i).id().equals(updatedDesign.id())) {
        designs.set(i, updatedDesign);
        return;
      }
    }

    throw new IllegalArgumentException(
        "Design not found: " + updatedDesign.id()
    );
  }

  public Workspace withDesigns(List<LoudspeakerDesign> updatedDesigns) {
    return new Workspace(id, name, preferences, state, updatedDesigns);
  }

  public Workspace updateDesign(LoudspeakerDesignId designId,
      java.util.function.UnaryOperator<LoudspeakerDesign> change) {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(change);
    var updated = new ArrayList<>(designs);
    for (int i = 0; i < updated.size(); i++) {
      var current = updated.get(i);
      if (current.id().equals(designId)) {
        var replacement = Objects.requireNonNull(change.apply(current));
        if (!replacement.id().equals(designId)) {
          throw new IllegalArgumentException("Cannot change a design ID");
        }
        if (replacement.equals(current)) {
          return this;
        }
        updated.set(i, replacement);
        return withDesigns(updated);
      }
    }
    throw new IllegalArgumentException("Design not found: " + designId);
  }

  public Workspace withName(String name) {
    return new Workspace(id, name, preferences, state, designs);
  }

  public Workspace withPreferences(WorkspacePreferences preferences) {
    return new Workspace(id, name, preferences, state, designs);
  }

  public Workspace withState(WorkspaceState state) {
    return new Workspace(
        id,
        name,
        preferences,
        state,
        designs
    );
  }
}
