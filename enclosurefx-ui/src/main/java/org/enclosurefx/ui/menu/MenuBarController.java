package org.enclosurefx.ui.menu;

import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ToggleGroup;
import org.enclosurefx.workspace.graph.GraphMatrix;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.event.EventHandler;
import javafx.scene.control.TextInputControl;
import org.enclosurefx.ui.units.QuantityField;
import org.enclosurefx.ui.units.TextFieldCommit;
import org.enclosurefx.application.settings.ApplicationSettingsService;
import org.enclosurefx.ui.actions.ApplicationActions;
import org.enclosurefx.ui.actions.EditActions;
import org.enclosurefx.ui.actions.WindowActions;
import org.enclosurefx.ui.actions.WorkspaceActions;
import org.enclosurefx.ui.i18n.Messages;

public final class MenuBarController {

  private static final Logger LOG = LogManager.getLogger(MenuBarController.class);

  @FXML
  private MenuBar menuBar;

  @FXML
  private Menu toolsMenu;

  @FXML
  private Menu viewMenu;

  @FXML
  private Menu windowMenu;

  @FXML private MenuItem newWorkspaceItem;
  @FXML private MenuItem openItem;
  @FXML private MenuItem saveItem;
  @FXML private MenuItem saveAsItem;
  @FXML private MenuItem closeItem;
  @FXML private MenuItem undoItem;
  @FXML private MenuItem redoItem;

  @FXML
  private Menu workspaceMenu;

  private static final KeyCodeCombination UNDO_SHORTCUT =
      new KeyCodeCombination(KeyCode.Z, KeyCombination.SHORTCUT_DOWN);
  private static final KeyCodeCombination REDO_SHORTCUT =
      new KeyCodeCombination(KeyCode.Z, KeyCombination.SHORTCUT_DOWN, KeyCombination.SHIFT_DOWN);

  private final EventHandler<KeyEvent> workspaceShortcutHandler =
      this::handleWorkspaceShortcut;

  private Runnable onWorkspacePreferences = () -> {};
  private Consumer<GraphMatrix> onGraphMatrixCommit = matrix -> {};
  private final java.util.EnumMap<GraphMatrix, RadioMenuItem> matrixItems =
      new java.util.EnumMap<>(GraphMatrix.class);

  public void setOnGraphMatrixCommit(Consumer<GraphMatrix> action) {
    onGraphMatrixCommit = java.util.Objects.requireNonNull(action);
  }

  public void setGraphMatrix(GraphMatrix matrix) {
    matrixItems.get(matrix).setSelected(true);
  }

  public void setOnWorkspacePreferences(Runnable action) {
    onWorkspacePreferences = action;
  }

  public void setWorkspaceOpen(boolean open) {
    workspaceMenu.setVisible(open);
    saveItem.setVisible(open);
    saveAsItem.setVisible(open);
    closeItem.setVisible(open);
    windowMenu.setVisible(open);
    viewMenu.setVisible(open);
    saveItem.setVisible(open);
    saveAsItem.setVisible(open);
    closeItem.setVisible(open);
    windowMenu.setVisible(open);
  }

  public void setHistoryAvailability(Optional<String> undoKey, Optional<String> redoKey) {
    undoItem.setDisable(undoKey.isEmpty());
    redoItem.setDisable(redoKey.isEmpty());
    undoItem.setText(undoKey
        .map(key -> Messages.get("menu_undo_action", Messages.get("history_" + key)))
        .orElseGet(() -> Messages.get("menu_undo")));
    redoItem.setText(redoKey
        .map(key -> Messages.get("menu_redo_action", Messages.get("history_" + key)))
        .orElseGet(() -> Messages.get("menu_redo")));
  }

  @FXML
  private void undo() {
    editActions.undo();
  }

  @FXML
  private void redo() {
    editActions.redo();
  }

  @FXML
  private void showWorkspacePreferences() {
    onWorkspacePreferences.run();
  }

  @FXML
  private MenuItem aboutItem;

  @FXML
  private MenuItem settingsItem;

  @FXML
  private SeparatorMenuItem settingsSeparator;

  @FXML
  private Menu openRecentMenu;

  @FXML
  private MenuItem optionsItem;

  @FXML
  private MenuItem exitItem;

  @FXML
  private SeparatorMenuItem exitSeparator;

  private final RecentWorkspaceFormatter recentWorkspaceFormatter = new RecentWorkspaceFormatter();

  private WorkspaceActions workspaceActions;
  private EditActions editActions;
  private WindowActions windowActions;
  private ApplicationActions applicationActions;
  private ApplicationSettingsService applicationSettingsService;

  @FXML
  private void initialize() {
    setWorkspaceOpen(false);
    initializeMatrixMenu();
    installAccelerators();
    // Workspace history owns Undo/Redo, even when a text editor has focus.
    menuBar.sceneProperty().addListener((observable, oldScene, newScene) -> {
      if (oldScene != null) {
        oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, workspaceShortcutHandler);
      }
      if (newScene != null) {
        newScene.addEventFilter(KeyEvent.KEY_PRESSED, workspaceShortcutHandler);
      }
    });
  }

  private void initializeMatrixMenu() {
    var submenu = new Menu(Messages.get("menu_graph_matrix"));
    var group = new ToggleGroup();
    for (var matrix : GraphMatrix.values()) {
      var item = new RadioMenuItem(matrix.label());
      item.setToggleGroup(group);
      item.setOnAction(event -> onGraphMatrixCommit.accept(matrix));
      matrixItems.put(matrix, item);
      submenu.getItems().add(item);
    }
    viewMenu.getItems().add(submenu);
    setGraphMatrix(GraphMatrix.THREE_BY_TWO);
  }

  public void configure(WorkspaceActions workspaceActions, EditActions editActions,
      WindowActions windowActions, ApplicationActions applicationActions,
      ApplicationSettingsService applicationSettingsService, MenuBarConfigurer menuBarConfigurer) {
    this.workspaceActions = workspaceActions;
    this.editActions = editActions;
    this.windowActions = windowActions;
    this.applicationActions = applicationActions;
    this.applicationSettingsService = applicationSettingsService;

    openRecentMenu.setOnShowing(event -> populateOpenRecentMenu());

    menuBarConfigurer.configure(this, windowActions, applicationActions);
  }

  public MenuBar menuBar() {
    return menuBar;
  }

  public Menu windowMenu() {
    return windowMenu;
  }

  public void configureForMacOs() {
    menuBar.setUseSystemMenuBar(true);

    settingsItem.setVisible(false);
    settingsSeparator.setVisible(false);
    aboutItem.setVisible(false);

    optionsItem.setVisible(false);
    toolsMenu.setVisible(false);

    exitItem.setVisible(false);
    exitSeparator.setVisible(false);
  }

  public void configureForWindows() {
    menuBar.setUseSystemMenuBar(false);

    settingsItem.setVisible(false);
    settingsSeparator.setVisible(false);
    aboutItem.setVisible(true);

    toolsMenu.setVisible(true);
    optionsItem.setVisible(true);

    exitItem.setVisible(true);
    exitSeparator.setVisible(true);
  }

  @FXML
  private void newWorkspace() {
    workspaceActions.newWorkspace();
  }

  @FXML
  private void openWorkspace() {
    workspaceActions.openWorkspace();
  }

  @FXML
  private void saveWorkspace() {
    workspaceActions.saveWorkspace();
  }

  @FXML
  private void saveWorkspaceAs() {
    workspaceActions.saveWorkspaceAs();
  }

  @FXML
  private void closeWorkspace() {
    workspaceActions.closeWorkspace();
  }

  @FXML
  private void showSettings() {
    applicationActions.showSettings();
  }

  @FXML
  private void showAbout() {
    applicationActions.showAbout();
  }

  @FXML
  private void quit() {
    applicationActions.quit();
  }

  private void handleWorkspaceShortcut(KeyEvent event) {
    if (event.isConsumed() || editActions == null || menuBar.getScene() == null) {
      return;
    }
    if (!(menuBar.getScene().getFocusOwner() instanceof TextInputControl field)) {
      return;
    }
    // Only our model-backed editors override JavaFX's local text history.
    // Other text inputs retain native Undo/Redo.
    if (!(field instanceof QuantityField<?>)
        && !(field.getProperties().get(TextFieldCommit.class) instanceof TextFieldCommit<?>)) {
      return;
    }
    if (REDO_SHORTCUT.match(event) || UNDO_SHORTCUT.match(event)) {
      // A pending text edit is not a model revision. Discard it before
      // navigating model history, preventing focus loss from committing it.
      if (field instanceof QuantityField<?> quantityField) {
        quantityField.refresh();
      } else if (field.getProperties().get(TextFieldCommit.class)
          instanceof TextFieldCommit<?> textFieldCommit) {
        textFieldCommit.discardPendingEdit();
      }
      if (REDO_SHORTCUT.match(event)) {
        if (!redoItem.isDisable()) {
          editActions.redo();
        }
      } else if (!undoItem.isDisable()) {
        editActions.undo();
      }
      event.consume();
    }
  }

  private void installAccelerators() {
    undoItem.setAccelerator(UNDO_SHORTCUT);
    redoItem.setAccelerator(REDO_SHORTCUT);
    newWorkspaceItem.setAccelerator(shortcut(KeyCode.N));
    openItem.setAccelerator(shortcut(KeyCode.O));
    saveItem.setAccelerator(shortcut(KeyCode.S));
    closeItem.setAccelerator(shortcut(KeyCode.W));
    saveAsItem.setAccelerator(new KeyCodeCombination(
        KeyCode.S, KeyCombination.SHORTCUT_DOWN, KeyCombination.SHIFT_DOWN));
  }

  private KeyCodeCombination shortcut(KeyCode keyCode) {
    return new KeyCodeCombination(keyCode, KeyCombination.SHORTCUT_DOWN);
  }

  private void populateOpenRecentMenu() {
    openRecentMenu.getItems().clear();

    var recent = applicationSettingsService.recentWorkspaces();

    for (var path : recent) {
      var item = new MenuItem(recentWorkspaceFormatter.format(path));

      item.setOnAction(event -> workspaceActions.openWorkspace(path));

      openRecentMenu.getItems().add(item);
    }

    if (!recent.isEmpty()) {
      openRecentMenu.getItems().add(new SeparatorMenuItem());
    }

    var clearItem = new MenuItem(Messages.get("menu_clear_recent"));

    clearItem.setDisable(recent.isEmpty());

    clearItem.setOnAction(event -> {
      try {
        applicationSettingsService.clearRecentWorkspaces();
        populateOpenRecentMenu();
      } catch (RuntimeException failure) {
        LOG.warn("Could not clear recently opened workspaces", failure);
      }
    });

    openRecentMenu.getItems().add(clearItem);
  }
}
