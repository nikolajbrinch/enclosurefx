package org.enclosurefx.ui.design;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableSet;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import org.enclosurefx.application.design.LoudspeakerDesignFactory;
import org.enclosurefx.application.workspace.WorkspaceSession;
import org.enclosurefx.application.command.AddDesignCommand;
import org.enclosurefx.application.command.RemoveDesignCommand;
import org.enclosurefx.application.command.WorkspaceCommand;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.graph.DesignLineStyle;
import org.enclosurefx.workspace.graph.DesignColourSlot;

public final class DesignSelectionPanelController {

  private final ObservableList<LoudspeakerDesign> designs =
      FXCollections.observableArrayList();

  // Checkmarks projected from WorkspaceState; active selection is graphed separately.
  private final ObservableSet<LoudspeakerDesignId> graphedDesignIds =
      FXCollections.observableSet();

  private Consumer<LoudspeakerDesign> onDesignUpdated = design -> {};
  private Runnable onGraphedDesignsChanged = () -> {};
  private Runnable onHistoryChanged = () -> {};
  private Runnable onAppearanceChanged = () -> {};
  private java.util.List<String> graphPalette = org.enclosurefx.workspace.graph.DesignColourPalette.COLOURS;
  private java.util.List<DesignLineStyle> linePalette = DesignLineStyle.DEFAULT_PALETTE;

  public void setLinePalette(java.util.List<DesignLineStyle> palette) {
    linePalette = java.util.List.copyOf(palette);
    designList.refresh();
  }

  public void setGraphPalette(java.util.List<String> palette) {
    graphPalette = java.util.List.copyOf(palette);
    designList.refresh();
  }

  @FXML
  private ListView<LoudspeakerDesign> designList;

  private WorkspaceSession workspaceSession;
  private boolean projectingState;

  @FXML
  private void initialize() {
    designList.setItems(designs);
    designList.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    designList.setCellFactory(list -> new DesignListCell(
        graphedDesignIds, this::toggleVisibility, this::isolateDesign,
        id -> graphPalette.get(workspaceSession.state().colourSlotFor(id).palettePosition()),
        id -> workspaceSession.state().colourSlotFor(id), this::changeColour,
        () -> graphPalette,
        id -> workspaceSession.state().lineStyleFor(id),
        id -> workspaceSession.state().lineStyleFor(id), this::changeLineStyle,
        () -> linePalette));

    designList.getSelectionModel().selectedItemProperty().addListener(
        (observable, previous, selected) -> {
          if (projectingState || workspaceSession == null || selected == null) {
            return;
          }
          commitSelection(selected.id(), workspaceSession.state().checkedDesignIds());
        });
  }

  public ReadOnlyObjectProperty<LoudspeakerDesign> selectedDesignProperty() {
    return designList.getSelectionModel().selectedItemProperty();
  }

  public void setWorkspaceSession(WorkspaceSession session) {
    workspaceSession = session;
    designs.setAll(session.workspace().designs());

    var current = session.state();
    var available = designs.stream().map(LoudspeakerDesign::id)
        .collect(java.util.stream.Collectors.toSet());
    var active = current.activeDesignId();
    if (active == null || !available.contains(active)) {
      active = designs.isEmpty() ? null : designs.getFirst().id();
    }

    var visible = new HashSet<>(current.checkedDesignIds());
    visible.retainAll(available);
    commitSelection(active, visible);
    projectState();
  }

  private void commitSelection(LoudspeakerDesignId active, Set<LoudspeakerDesignId> visible) {
    // 'visible' denotes explicitly checked comparison designs, not the derived graph union.
    if (!workspaceSession.execute(
        new org.enclosurefx.application.command.SetDesignSelectionCommand(active, visible))) {
      projectState();
      return;
    }
    projectState();
    onGraphedDesignsChanged.run();
  }

  private void projectState() {
    if (workspaceSession == null) {
      return;
    }
    projectingState = true;
    try {
      var state = workspaceSession.state();
      graphedDesignIds.clear();
      graphedDesignIds.addAll(state.checkedDesignIds());
      var selected = designs.stream()
          .filter(design -> design.id().equals(state.activeDesignId()))
          .findFirst().orElse(null);
      if (selected == null) {
        designList.getSelectionModel().clearSelection();
      } else if (designList.getSelectionModel().getSelectedItem() != selected) {
        designList.getSelectionModel().select(selected);
      }
      designList.refresh();
    } finally {
      projectingState = false;
    }
  }

  private void toggleVisibility(LoudspeakerDesignId designId, boolean visible) {
    if (workspaceSession == null) {
      return;
    }
    var current = workspaceSession.state();
    var ids = new HashSet<>(current.checkedDesignIds());
    if (visible) {
      ids.add(designId);
    } else {
      ids.remove(designId);
    }
    commitSelection(current.activeDesignId(), ids);
  }

  private void isolateDesign(LoudspeakerDesign design) {
    if (workspaceSession != null && design != null) {
      commitSelection(design.id(), Set.of(design.id()));
    }
  }

  private void changeColour(LoudspeakerDesignId id, DesignColourSlot colourSlot) {
    if (workspaceSession == null) return;
    if (workspaceSession.updateDesignColour(id, colourSlot)) {
      designList.refresh();
      onAppearanceChanged.run();
      onHistoryChanged.run();
    }
  }

  private void changeLineStyle(LoudspeakerDesignId id, DesignLineStyle lineStyle) {
    if (workspaceSession == null) return;
    if (workspaceSession.updateDesignLineStyle(id, lineStyle)) {
      designList.refresh();
      onAppearanceChanged.run();
      onHistoryChanged.run();
    }
  }

  public void setOnAppearanceChanged(Runnable callback) {
    onAppearanceChanged = java.util.Objects.requireNonNull(callback);
  }

  public ObservableSet<LoudspeakerDesignId> graphedDesignIds() {
    return FXCollections.unmodifiableObservableSet(graphedDesignIds);
  }

  public List<LoudspeakerDesign> graphedDesigns() {
    var state = workspaceSession.state();
    var checked = state.checkedDesignIds();
    return designs.stream().filter(design -> checked.contains(design.id())
        || design.id().equals(state.activeDesignId())).toList();
  }

  public void executeCommand(WorkspaceCommand command) {
    if (!workspaceSession.execute(command)) {
      return;
    }

    var previous = List.copyOf(designs);
    var updated = workspaceSession.workspace().designs();
    projectingState = true;
    try {
      designs.setAll(updated);
    } finally {
      projectingState = false;
    }
    projectState();

    var active = designList.getSelectionModel().getSelectedItem();
    if (active != null) {
      var before = previous.stream()
          .filter(existing -> existing.id().equals(active.id()))
          .findFirst().orElse(null);
      if (!active.equals(before)) {
        onDesignUpdated.accept(active);
      }
    }

    if (!previous.equals(updated)) {
      onGraphedDesignsChanged.run();
    }
    onHistoryChanged.run();
  }

  public void refreshAfterHistoryNavigation() {
    if (workspaceSession == null) {
      return;
    }
    var revisedDesigns = workspaceSession.workspace().designs();
    boolean designsChanged = !designs.equals(revisedDesigns);
    if (designsChanged) {
      projectingState = true;
      try {
        designs.setAll(revisedDesigns);
      } finally {
        projectingState = false;
      }
    }
    projectState();
    if (designsChanged) {
      onDesignUpdated.accept(designList.getSelectionModel().getSelectedItem());
      onGraphedDesignsChanged.run();
    }
    onHistoryChanged.run();
  }

  private void projectUpdatedDesign(LoudspeakerDesign updatedDesign) {
    for (var i = 0; i < designs.size(); i++) {
      if (designs.get(i).id().equals(updatedDesign.id())) {
        designs.set(i, updatedDesign);
        projectState();
        onDesignUpdated.accept(updatedDesign);
        return;
      }
    }
    throw new IllegalArgumentException("Design not found: " + updatedDesign.id());
  }

  public void setOnDesignUpdated(Consumer<LoudspeakerDesign> callback) {
    onDesignUpdated = callback;
  }

  public void setOnHistoryChanged(Runnable callback) {
    onHistoryChanged = callback;
  }

  public void setOnGraphedDesignsChanged(Runnable callback) {
    onGraphedDesignsChanged = callback;
  }

  @FXML
  private void addDesign() {
    var design = LoudspeakerDesignFactory.create("[untitled]");
    executeCommand(new AddDesignCommand(design));
    commitSelection(design.id(), workspaceSession.state().checkedDesignIds());
    designList.scrollTo(design);
  }

  @FXML
  private void removeDesign() {
    if (workspaceSession == null) {
      return;
    }
    var selected = designList.getSelectionModel().getSelectedItem();
    if (selected != null) {
      executeCommand(new RemoveDesignCommand(selected.id()));
    }
  }
}
