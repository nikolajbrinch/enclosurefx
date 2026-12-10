package org.enclosurefx.ui.workspace;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import javafx.application.Platform;
import javafx.event.Event;
import java.util.ArrayList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.enclosurefx.application.context.ApplicationContext;
import org.enclosurefx.application.platform.ApplicationFiles;
import org.enclosurefx.application.workspace.WorkspaceSession;
import org.enclosurefx.platform.filesystem.FileVersion;
import org.enclosurefx.ui.actions.ApplicationActions;
import org.enclosurefx.ui.menu.MenuBarConfigurer;
import org.enclosurefx.ui.actions.StageWindowActions;
import org.enclosurefx.ui.actions.WorkspaceWindowActions;
import org.enclosurefx.ui.actions.WorkspaceEditActions;
import org.enclosurefx.ui.appearance.AppearanceManager;
import org.enclosurefx.ui.platform.WorkspaceWindowBoundsListener;
import org.enclosurefx.ui.platform.WorkspaceWindowBoundsResolver;
import org.enclosurefx.ui.window.DialogWindowManager;
import org.enclosurefx.ui.units.UnitManager;
import org.enclosurefx.ui.i18n.Messages;
import org.enclosurefx.workspace.Workspace;

public final class WorkspaceWindowManager {

  private static final Logger LOG = LogManager.getLogger(WorkspaceWindowManager.class);

  private final ApplicationActions applicationActions;
  private final AppearanceManager appearanceManager;
  private final UnitManager unitManager;
  private final DialogWindowManager dialogWindowManager;
  private final ApplicationContext applicationContext;
  private final WorkspaceFileDialogs fileDialogs;
  private final MenuBarConfigurer menuBarConfigurer;

  private final Map<WorkspaceSession, Stage> windows = new IdentityHashMap<>();
  // The disk version authorized when opened or last saved, not the current version at Save time.
  private final Map<WorkspaceSession, FileVersion> savedFileVersions = new IdentityHashMap<>();
  private final Map<Stage, WorkspaceController> controllers = new IdentityHashMap<>();
  private boolean quitting;
  private final Map<Stage, WorkspaceWindowBoundsListener> boundsListeners = new IdentityHashMap<>();

  public WorkspaceWindowManager(ApplicationContext applicationContext, WorkspaceFileDialogs fileDialogs,
      ApplicationActions applicationActions, AppearanceManager appearanceManager, UnitManager unitManager, DialogWindowManager dialogWindowManager, MenuBarConfigurer menuBarConfigurer) {
    this.applicationContext = applicationContext;
    this.fileDialogs = fileDialogs;
    this.applicationActions = applicationActions;
    this.appearanceManager = appearanceManager;
    this.unitManager = unitManager;
    this.dialogWindowManager = dialogWindowManager;
    this.menuBarConfigurer = menuBarConfigurer;
    applicationContext.applicationSettingsService().addPreferencesListener(preferences ->
        controllers.values().forEach(controller -> {
          controller.setGraphPalettes(preferences);
          controller.setCalculationPrecision(preferences.calculationPrecision());
        }));
  }

  public void newWorkspace() {
    showWorkspace(new Stage(), createWorkspaceSession());
  }

  public void newWorkspace(Stage stage) {
    showWorkspace(stage, createWorkspaceSession());
  }

  /** Restore the most recent workspace only when explicitly enabled. */
  public void startWorkspace(Stage stage) {
    var settings = applicationContext.applicationSettingsService();
    if (settings.preferences().openRecentWorkspaceOnStartup()) {
      var recent = settings.recentWorkspaces();
      if (!recent.isEmpty()) {
        var path = normalize(recent.getFirst());
        if (Files.notExists(path)) {
          try {
            settings.removeRecentWorkspace(path);
          } catch (RuntimeException failure) {
            LOG.warn("Could not remove missing startup workspace {} from recent workspaces", path, failure);
          }
        } else if (Files.isRegularFile(path)) {
          final WorkspaceOpenOperation.OpenedWorkspace opened;
          try {
            opened = readWorkspaceAtVersion(path);
          } catch (IOException | RuntimeException exception) {
            LOG.warn("Could not restore recent workspace {}; starting with an empty workspace",
                path, exception);
            fileDialogs.showWorkspaceOpenError(stage, path, exception);
            newWorkspace(stage);
            return;
          }
          var session = WorkspaceSession.open(opened.workspace(), path);
          savedFileVersions.put(session, opened.version());
          showWorkspace(stage, session);
          // A recent-list persistence failure is not a failed workspace restore.
          try {
            settings.addRecentWorkspace(path);
          } catch (RuntimeException failure) {
            LOG.warn("Could not update recent workspaces after restoring {}", path, failure);
          }
          return;
        }
      }
    }
    newWorkspace(stage);
  }

  private WorkspaceSession createWorkspaceSession() {
    return WorkspaceSession.create(Workspace.create("Untitled"));
  }

  public void openWorkspace(WorkspaceSession session) {
    var owner = windows.get(session);

    fileDialogs.openWorkspace(owner).ifPresent(path -> openWorkspace(path, owner));
  }

  /** Open a recent workspace from the originating window, for correctly owned dialogs. */
  public void openWorkspace(WorkspaceSession session, Path path) {
    openWorkspace(path, windows.get(session));
  }

  public void openWorkspace(Path path) {
    openWorkspace(path, null);
  }

  private void openWorkspace(Path path, Stage owner) {
    var normalizedPath = normalize(path);

    if (Files.notExists(normalizedPath)) {
      missingWorkspace(normalizedPath, owner);
      return;
    }

    var existing = findOpenWorkspace(normalizedPath);

    if (existing.isPresent()) {
      activateWorkspace(existing.get().getValue());
      return;
    }

    var reusable = findReusableWorkspace();
    final WorkspaceOpenOperation.OpenedWorkspace opened;
    try {
      opened = readWorkspaceAtVersion(normalizedPath);
    } catch (IOException | RuntimeException exception) {
      // The file may disappear after the preflight check.
      if (Files.notExists(normalizedPath)) {
        missingWorkspace(normalizedPath, owner);
        return;
      }
      LOG.warn("Could not open workspace {}", normalizedPath, exception);
      fileDialogs.showWorkspaceOpenError(owner, normalizedPath, exception);
      return;
    }
    var session = WorkspaceSession.open(opened.workspace(), normalizedPath);
    savedFileVersions.put(session, opened.version());

    // Opening the workspace must not depend on persisting a secondary recent-list entry.
    try {
      applicationContext.applicationSettingsService().addRecentWorkspace(normalizedPath);
    } catch (RuntimeException failure) {
      LOG.warn("Could not update recent workspaces after opening {}", normalizedPath, failure);
    }

    if (reusable.isPresent()) {
      replaceWorkspace(reusable.get(), session);
      return;
    }

    showWorkspace(new Stage(), session);
  }

  private WorkspaceOpenOperation.OpenedWorkspace readWorkspaceAtVersion(Path path) throws IOException {
    return WorkspaceOpenOperation.readAtVersion(path, applicationContext.getWorkspaceSerializer());
  }

  private void missingWorkspace(Path path, Stage owner) {
    try {
      applicationContext.applicationSettingsService().removeRecentWorkspace(path);
    } catch (RuntimeException failure) {
      LOG.warn("Could not remove missing workspace {} from recent workspaces", path, failure);
    }
    fileDialogs.showWorkspaceNotFound(owner, path);
  }

  private Optional<Map.Entry<WorkspaceSession, Stage>> findOpenWorkspace(Path path) {

    return windows.entrySet().stream()
        .filter(entry -> entry.getKey().path()
            .map(openPath -> sameWorkspaceFile(openPath, path)).orElse(false))
        .findFirst();
  }

  private Optional<Map.Entry<WorkspaceSession, Stage>> findReusableWorkspace() {

    return windows.entrySet().stream().filter(entry -> entry.getKey().path().isEmpty()).filter(entry -> !entry.getKey().dirty())
        .findFirst();
  }

  private void replaceWorkspace(Map.Entry<WorkspaceSession, Stage> entry, WorkspaceSession session) {
    var stage = entry.getValue();

    disposeWindow(entry.getKey(), stage);

    showWorkspace(stage, session);
  }

  private Path normalize(Path path) {
    return path.toAbsolutePath().normalize();
  }

  private boolean sameWorkspaceFile(Path first, Path second) {
    var normalizedFirst = normalize(first);
    var normalizedSecond = normalize(second);
    if (normalizedFirst.equals(normalizedSecond)) {
      return true;
    }
    try {
      return Files.exists(normalizedFirst) && Files.exists(normalizedSecond)
          && Files.isSameFile(normalizedFirst, normalizedSecond);
    } catch (IOException exception) {
      return false;
    }
  }

  private void activateWorkspace(Stage stage) {
    if (stage.isIconified()) {
      stage.setIconified(false);
    }
    stage.toFront();
    stage.requestFocus();
  }

  public void saveWorkspace(WorkspaceSession session) {
    saveWorkspaceWithResult(session);
  }

  private boolean saveWorkspaceWithResult(WorkspaceSession session) {
    return session.path()
        .map(path -> saveWorkspace(session, path, savedFileVersions.get(session)))
        .orElseGet(() -> saveWorkspaceAsWithResult(session));
  }

  public void saveWorkspaceAs(WorkspaceSession session) {
    saveWorkspaceAsWithResult(session);
  }

  private boolean saveWorkspaceAsWithResult(WorkspaceSession session) {
    var owner = windows.get(session);
    return fileDialogs.saveWorkspace(owner)
        .map(path -> {
          var destination = normalize(path);
          // Save As to this session's own path is still an ordinary save: the
          // expected version must come from the original opening/last save.
          if (session.path().map(open -> sameWorkspaceFile(open, destination)).orElse(false)) {
            return saveWorkspace(session, destination, savedFileVersions.get(session));
          }

          final FileVersion selectedVersion;
          try {
            selectedVersion = FileVersion.capture(destination);
          } catch (IOException failure) {
            LOG.warn("Could not inspect Save As destination {}", destination, failure);
            fileDialogs.showWorkspaceSaveError(owner, destination, failure);
            return false;
          }

          // The native chooser already obtains overwrite confirmation. Capture
          // the selected file version after it returns; no duplicate prompt.
          return saveWorkspace(session, destination, selectedVersion);
        })
        .orElse(false);
  }

  private boolean saveWorkspace(WorkspaceSession session, Path path, FileVersion expected) {
    var normalizedPath = normalize(path);
    var existing = findOpenWorkspace(normalizedPath);
    if (existing.isPresent() && existing.get().getKey() != session) {
      fileDialogs.showWorkspaceAlreadyOpen(windows.get(session), workspaceTitle(existing.get().getKey()));
      activateWorkspace(existing.get().getValue());
      return false;
    }

    var name = ApplicationFiles.workspaceName(normalizedPath.getFileName().toString());
    var savedWorkspace = session.workspace().name().equals(name)
        ? session.workspace()
        : session.workspace().withName(name);

    var authorized = expected;
    while (true) {
      try {
        if (authorized == null) {
          throw new IllegalStateException("No recorded disk version for " + normalizedPath);
        }
        var version = WorkspaceSaveOperation.saveIfUnchanged(
            session, normalizedPath, savedWorkspace, applicationContext.getWorkspaceSerializer(), authorized);
        savedFileVersions.put(session, version);
        break;
      } catch (IOException | RuntimeException failure) {
        LOG.warn("Could not save workspace {}", normalizedPath, failure);
        if (!SaveConflictCause.containsConflict(failure)) {
          fileDialogs.showWorkspaceSaveError(windows.get(session), normalizedPath, failure);
          return false;
        }
        switch (fileDialogs.confirmWorkspaceSaveConflict(windows.get(session), normalizedPath)) {
          case CANCEL -> {
            return false;
          }
          case SAVE_AS -> {
            return saveWorkspaceAsWithResult(session);
          }
          case OVERWRITE -> {
            // The user explicitly authorizes the version on disk *now*.
            // If it changes again during writing, the next attempt reports a
            // fresh conflict instead of silently overriding it.
            try {
              authorized = FileVersion.capture(normalizedPath);
            } catch (IOException inspectFailure) {
              LOG.warn("Could not inspect conflicting workspace {}", normalizedPath, inspectFailure);
              fileDialogs.showWorkspaceSaveError(windows.get(session), normalizedPath, inspectFailure);
              return false;
            }
          }
        }
      }
    }

    updateTitle(session);
    // Saving succeeded even if updating the recent-files list fails. Never
    // present that secondary settings failure as a failed workspace save.
    try {
      applicationContext.applicationSettingsService().addRecentWorkspace(normalizedPath);
    } catch (RuntimeException failure) {
      LOG.warn("Could not update recent workspaces", failure);
    }
    return true;
  }

  public void closeWorkspace(WorkspaceSession session) {
    var stage = windows.get(session);

    if (stage == null) {
      return;
    }

    // Stage.close() directly hides the window and bypasses onCloseRequest.
    // Dispatch the same close request as the native window close button so
    // the existing save/discard/cancel handler can veto closing.
    var request = new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST);
    Event.fireEvent(stage, request);
    if (!request.isConsumed()) {
      stage.hide();
    }
  }

  public void bringAllToFront() {
    windows.values().forEach(Stage::toFront);
  }

  /**
   * Application Quit is a two-phase operation. Ask about every dirty
   * workspace before hiding any window; Cancel leaves all windows open.
   * Do not call Platform.exit() until every document is resolved.
   */
  public void quit() {
    if (quitting) {
      return;
    }
    quitting = true;
    try {
      var open = new ArrayList<>(windows.entrySet());
      // Resolve the focused document first, then prompt for any other dirty windows.
      open.sort((a, b) -> Boolean.compare(b.getValue().isFocused(), a.getValue().isFocused()));
      for (var entry : open) {
        var controller = controllers.get(entry.getValue());
        if (controller != null) {
          controller.commitPendingEdits();
        }
        if (!canCloseWorkspace(entry.getKey())) {
          return;
        }
      }
      for (var entry : open) {
        var stage = entry.getValue();
        disposeWindow(entry.getKey(), stage);
        stage.hide();
      }
      Platform.exit();
    } finally {
      quitting = false;
    }
  }

  private void disposeWindow(WorkspaceSession session, Stage stage) {
    savedFileVersions.remove(session);
    disposeBoundsListener(stage);
    var controller = controllers.remove(stage);
    if (controller != null) {
      controller.dispose();
    }
    var scene = stage.getScene();
    if (scene != null) {
      appearanceManager.unregister(scene);
      unitManager.unregister(scene);
    }
    windows.remove(session);
  }

  private void showWorkspace(Stage stage, WorkspaceSession session) {
    try {
      var loader = new FXMLLoader(
          WorkspaceWindowManager.class.getResource("/org/enclosurefx/ui/workspace/Workspace.fxml"),
          Messages.bundle());

      Parent root = loader.load();

      WorkspaceController controller = loader.getController();
      controller.setKernel(applicationContext.kernel());

      controller.setCalculationPrecision(applicationContext.applicationSettingsService().preferences().calculationPrecision());
      controller.setWorkspaceSession(session);
      controller.setGraphPalettes(applicationContext.applicationSettingsService().preferences());

      var workspaceActions = new WorkspaceWindowActions(session, this, controller::commitPendingEdits);
      var editActions = new WorkspaceEditActions(session, controller::refreshAfterHistoryNavigation);
      var windowActions = new StageWindowActions(stage, this);

      controller.configureMenuBar(workspaceActions, editActions, windowActions, applicationContext.applicationSettingsService(), applicationActions, dialogWindowManager, menuBarConfigurer);
      controller.configureDesignActions(
          applicationContext.driverService(),
          dialogWindowManager,
          stage
      );
      var scene = new Scene(root);

      replaceScene(stage, scene);

      stage.setScene(scene);

      configureWindowBounds(stage, session);

      windows.put(session, stage);
      controllers.put(stage, controller);

      updateTitle(session);

      session.setOnDirtyChanged(() -> updateTitle(session));

      stage.setOnCloseRequest(event -> {
        controller.commitPendingEdits();
        if (!canCloseWorkspace(session)) {
          event.consume();
          return;
        }
        disposeWindow(session, stage);
        if (windows.isEmpty()) {
          controller.setWorkspaceMenuOpen(false);
        }
      });

      root.applyCss();
      root.layout();

      stage.show();

    } catch (IOException e) {
      throw new RuntimeException("Could not open workspace window", e);
    }
  }

  private void configureWindowBounds(Stage stage, WorkspaceSession session) {
    var bounds = WorkspaceWindowBoundsResolver.resolve(session.workspace().state().windowBounds());

    stage.setX(bounds.x());
    stage.setY(bounds.y());
    stage.setWidth(bounds.width());
    stage.setHeight(bounds.height());

    var listener = new WorkspaceWindowBoundsListener(stage,
        windowBounds -> session.execute(new org.enclosurefx.application.command.SetWindowBoundsCommand(windowBounds)));
    listener.install();
    boundsListeners.put(stage, listener);
  }

  private void disposeBoundsListener(Stage stage) {
    var listener = boundsListeners.remove(stage);
    if (listener != null) {
      listener.uninstall();
    }
  }

  private void updateTitle(WorkspaceSession session) {
    var stage = windows.get(session);

    if (stage == null) {
      return;
    }

    var title = workspaceTitle(session);

    if (session.dirty()) {
      title += " *";
    }

    stage.setTitle(title + " — EnclosureFX");
  }

  private boolean canCloseWorkspace(WorkspaceSession session) {
    if (!session.dirty()) {
      return true;
    }

    var owner = windows.get(session);
    // On macOS an owned dialog may otherwise appear over the previously active
    // workspace when Quit iterates through multiple documents.
    if (owner != null) {
      activateWorkspace(owner);
    }
    return WorkspaceCloseOperation.canClose(
        session,
        () -> fileDialogs.confirmSaveChanges(owner, workspaceTitle(session)),
        () -> saveWorkspaceWithResult(session));
  }

  private void replaceScene(Stage stage, Scene scene) {
    var oldScene = stage.getScene();

    if (oldScene != null) {
      appearanceManager.unregister(oldScene);
      unitManager.unregister(oldScene);
    }

    appearanceManager.register(scene);
    unitManager.register(scene);
    stage.setScene(scene);
  }

  private String workspaceTitle(WorkspaceSession session) {
    return session.path().map(Path::getFileName).map(Path::toString).map(ApplicationFiles::workspaceName)
        .orElse(session.workspace().name());
  }
}
