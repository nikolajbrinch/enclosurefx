package org.enclosurefx.application.workspace;

import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.HashSet;
import java.util.List;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.application.history.History;
import org.enclosurefx.application.history.HistorySettings;
import org.enclosurefx.application.history.InMemoryHistoryStore;
import java.util.Objects;
import java.util.Optional;
import org.enclosurefx.workspace.Workspace;
import org.enclosurefx.application.command.WorkspaceCommand;
import org.enclosurefx.application.command.HistoryCommand;
import org.enclosurefx.application.command.SetDesignColourCommand;
import org.enclosurefx.application.command.SetDesignLineStyleCommand;
import org.enclosurefx.application.command.CommandDescriptions;
import org.enclosurefx.application.handler.CommandDispatcher;
import org.enclosurefx.workspace.WorkspacePreferences;
import org.enclosurefx.workspace.WorkspaceState;

public final class WorkspaceSession {
  private static final Logger LOG = LogManager.getLogger(WorkspaceSession.class);

  private Workspace workspace;
  private History<WorkspaceRevision> history;

  private Path path;
  private boolean dirty;
  // Value-based savepoint, independent of serialization internals and history cursor.
  private WorkspaceSavepoint savedSnapshot;

  private Runnable onDirtyChanged = () -> {
  };

  private WorkspaceSession(Workspace workspace,
      Path path) {
    this.workspace = Objects.requireNonNull(workspace);
    this.path = path;
    this.history = newHistory(workspace);
    captureSavepoint(workspace);
  }

  private static History<WorkspaceRevision> newHistory(Workspace initial) {
    return new History<>(new WorkspaceRevision(initial, "", ""),
        new InMemoryHistoryStore<>(), HistorySettings.defaults());
  }

  public static WorkspaceSession create(Workspace workspace) {
    return new WorkspaceSession(
        workspace,
        null
    );
  }

  public static WorkspaceSession open(Workspace workspace, Path path) {
    return new WorkspaceSession(
        workspace,
        Objects.requireNonNull(path)
    );
  }

  public Workspace workspace() {
    return workspace;
  }

  public Optional<Path> path() {
    return Optional.ofNullable(path);
  }

  public boolean dirty() {
    return dirty;
  }

  /** Legacy notification hook. Dirty is always derived from the persisted document. */
  @Deprecated
  public void markDirty() {
    refreshDirty();
  }

  private void setDirty(boolean next) {
    if (dirty == next) return;
    dirty = next;
    LOG.debug("Workspace dirty changed: {}", dirty);
    onDirtyChanged.run();
  }

  private void captureSavepoint(Workspace saved) {
    savedSnapshot = WorkspaceSavepoint.from(saved);
  }

  private boolean atSavepoint() {
    return WorkspaceSavepoint.from(workspace).equals(savedSnapshot);
  }

  private void refreshDirty() {
    setDirty(!atSavepoint());
  }

  public void markSaved(Path path) {
    markSaved(workspace, path);
  }

  public void markSaved(Workspace savedWorkspace, Path path) {
    this.workspace = Objects.requireNonNull(savedWorkspace);
    // Saving is not an undoable edit. If serialization normalized designs,
    // start a new baseline instead of fabricating a user command.
    if (!history.current().workspace().designs().equals(savedWorkspace.designs())
        || !history.current().workspace().name().equals(savedWorkspace.name())) {
      history = newHistory(savedWorkspace);
    }
    this.path = Objects.requireNonNull(path);
    captureSavepoint(savedWorkspace);
    refreshDirty();
    LOG.debug("Workspace saved: savepoint=true dirty={} undoAvailable={} redoAvailable={}",
        dirty, canUndo(), canRedo());
  }

  public void setOnDirtyChanged(Runnable onDirtyChanged) {
    this.onDirtyChanged = onDirtyChanged;
  }

  public boolean execute(WorkspaceCommand command) {
    Objects.requireNonNull(command);
    String commandType = command.getClass().getSimpleName();
    LOG.debug("Command received: {}", commandType);

    var before = workspace;
    var after = Objects.requireNonNull(CommandDispatcher.execute(command, before));
    if (!before.id().equals(after.id())) {
      throw new IllegalArgumentException("A workspace command cannot change workspace identity");
    }

    boolean designsChanged = !before.designs().equals(after.designs());
    boolean changed = designsChanged
        || !before.name().equals(after.name())
        || !before.preferences().equals(after.preferences())
        || !before.state().equals(after.state());
    if (!changed) {
      LOG.debug(
          "Command executed: {} changed=false historyRecorded=false dirty={}",
          commandType, dirty);
      return false;
    }

    workspace = after;
    boolean historyRecorded = false;
    if (command instanceof HistoryCommand) {
      historyRecorded = history.record(
          new WorkspaceRevision(after, CommandDescriptions.key(command), commandType));
      LOG.debug(
          "History recorded: {} undoAvailable={} redoAvailable={}",
          historyRecorded, history.canUndo(), history.canRedo());
    }

    refreshDirty();
    LOG.debug(
        "Command executed: {} changed=true historyRecorded={} dirty={}",
        commandType, historyRecorded, dirty);
    return true;
  }

  public Optional<String> undoDescriptionKey() {
    return history.undoEntry().map(WorkspaceRevision::actionKey);
  }

  public Optional<String> redoDescriptionKey() {
    return history.redoEntry().map(WorkspaceRevision::actionKey);
  }

  public boolean canUndo() {
    return history.canUndo();
  }

  public boolean canRedo() {
    return history.canRedo();
  }

  public boolean undo() {
    var undone = history.undoEntry();
    String actionKey = undone.map(WorkspaceRevision::actionKey).orElse("");
    String commandType = undone.map(WorkspaceRevision::commandType).orElse("");
    var previous = history.undo();
    if (previous.isEmpty()) {
      LOG.debug("Undo: changed=false dirty={} savepoint={} undoAvailable={} redoAvailable={}",
          dirty, atSavepoint(), canUndo(), canRedo());
      return false;
    }
    restoreRevision(previous.orElseThrow().workspace());
    LOG.debug("Undo: changed=true command={} actionKey={} dirty={} savepoint={} undoAvailable={} redoAvailable={}",
        commandType, actionKey, dirty, atSavepoint(), canUndo(), canRedo());
    return true;
  }

  public boolean redo() {
    var redone = history.redoEntry();
    String actionKey = redone.map(WorkspaceRevision::actionKey).orElse("");
    String commandType = redone.map(WorkspaceRevision::commandType).orElse("");
    var next = history.redo();
    if (next.isEmpty()) {
      LOG.debug("Redo: changed=false dirty={} savepoint={} undoAvailable={} redoAvailable={}",
          dirty, atSavepoint(), canUndo(), canRedo());
      return false;
    }
    restoreRevision(next.orElseThrow().workspace());
    LOG.debug("Redo: changed=true command={} actionKey={} dirty={} savepoint={} undoAvailable={} redoAvailable={}",
        commandType, actionKey, dirty, atSavepoint(), canUndo(), canRedo());
    return true;
  }

  /** Restore history-owned edits without undoing non-history window/selection state. */
  private void restoreRevision(Workspace revision) {
    var available = new HashSet<org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId>();
    revision.designs().forEach(design -> available.add(design.id()));
    var currentState = workspace.state();
    var checked = new HashSet<>(currentState.checkedDesignIds());
    checked.retainAll(available);
    var active = currentState.activeDesignId();
    if (active != null && !available.contains(active)) {
      active = revision.designs().isEmpty() ? null : revision.designs().getFirst().id();
    }
    var restoredState = revision.state()
        .withWindowBounds(currentState.windowBounds())
        .withGraphMatrix(currentState.graphMatrix())
        .withDesignSelection(active, checked);
    workspace = revision.withState(restoredState);
    refreshDirty();
  }

  public WorkspacePreferences preferences() {
    return workspace.preferences();
  }

  public void updatePreferences(WorkspacePreferences preferences) {
    execute(new org.enclosurefx.application.command.SetWorkspacePreferencesCommand(preferences));
  }

  public boolean updateDesignColour(org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId id, org.enclosurefx.workspace.graph.DesignColourSlot colourSlot) {
    return execute(new SetDesignColourCommand(id, colourSlot));
  }

  public boolean updateDesignLineStyle(org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId id,
      org.enclosurefx.workspace.graph.DesignLineStyle style) {
    return execute(new SetDesignLineStyleCommand(id, style));
  }

  public WorkspaceState state() {
    return workspace.state();
  }

  /** Only for projecting an externally obtained complete workspace state.
   *  User edits must use execute(WorkspaceCommand). */
  @Deprecated
  public void updateState(WorkspaceState state) {
    if (!workspace.state().equals(state)) {
      workspace = workspace.withState(state);
      refreshDirty();
    }
  }
}
