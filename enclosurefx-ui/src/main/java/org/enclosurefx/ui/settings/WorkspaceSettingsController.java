package org.enclosurefx.ui.settings;

import org.enclosurefx.ui.i18n.Messages;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.enclosurefx.workspace.graph.GraphPreferences;

public final class WorkspaceSettingsController extends AbstractPreferencesDialog {
  @FXML private TreeView<String> settingsTree;
  @FXML private StackPane contentPane;

  private final GraphAxisPane axisPane = new GraphAxisPane();
  private final GraphGridPane gridPane = new GraphGridPane();
  private final ScrollPane axisScroll = new ScrollPane(axisPane);
  private final ScrollPane gridScroll = new ScrollPane(gridPane);
  private Consumer<GraphPreferences> onApply;

  @FXML
  private void initialize() {
    axisScroll.setFitToWidth(true);
    axisScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    axisScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
    gridScroll.setFitToWidth(true);
    gridScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    gridScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
    var root = new TreeItem<>(Messages.get("settings_workspace_tree_workspace"));
    var graphs = new TreeItem<>(Messages.get("settings_workspace_tree_graphs"));
    var axis = new TreeItem<>(Messages.get("settings_workspace_tree_axis"));
    var grid = new TreeItem<>(Messages.get("settings_workspace_tree_grid"));
    graphs.getChildren().addAll(axis, grid);
    graphs.setExpanded(true);
    root.getChildren().add(graphs);
    settingsTree.setRoot(root);
    settingsTree.setShowRoot(false);
    settingsTree.getSelectionModel().selectedItemProperty().addListener(
        (obs, previous, selected) -> {
          contentPane.getChildren().setAll(selected == grid ? gridScroll : axisScroll);
        });
    settingsTree.getSelectionModel().select(axis);
  }

  public void configure(Stage stage, GraphPreferences preferences,
      Consumer<GraphPreferences> onApply) {
    configureDialog(stage);
    this.onApply = onApply;
    axisPane.setPreferences(preferences);
    gridPane.setPreferences(preferences.grid());
    validProperty().bind(axisPane.validProperty());
  }

  @Override
  protected boolean applyPreferences() {
    onApply.accept(axisPane.preferences().withGrid(gridPane.preferences()));
    return true;
  }
}
