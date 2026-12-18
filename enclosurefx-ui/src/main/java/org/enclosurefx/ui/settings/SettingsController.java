package org.enclosurefx.ui.settings;

import org.enclosurefx.ui.i18n.Messages;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.Parent;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.enclosurefx.application.settings.ApplicationPreferences;
import org.enclosurefx.application.settings.ApplicationSettingsService;

public final class SettingsController extends AbstractPreferencesDialog {

  @FXML
  private TreeView<String> settingsTree;

  @FXML
  private StackPane contentPane;

  private ApplicationSettingsService settingsService;

  private Parent generalPane;
  private GeneralPaneController generalController;
  private TreeItem<String> generalItem;
  private Parent appearancePane;
  private Parent unitsPane;
  private Parent graphPalettePane;
  private AppearancePaneController appearanceController;
  private UnitsPaneController unitsController;
  private GraphPalettePaneController graphPaletteController;
  private TreeItem<String> appearanceItem;
  private TreeItem<String> graphPaletteItem;
  private TreeItem<String> unitsItem;

  @FXML
  private void initialize() {
    loadPages();
    configureNavigation();
  }

  public void configure(Stage stage, ApplicationSettingsService settingsService) {
    configureDialog(stage);
    this.settingsService = settingsService;

    var preferences = settingsService.preferences();
    generalController.setOpenRecentWorkspaceOnStartup(preferences.openRecentWorkspaceOnStartup());
    generalController.setCalculationPrecision(preferences.calculationPrecision());
    appearanceController.setAppearance(preferences.appearance());
    graphPaletteController.setPalette(preferences.graphPalette());
    graphPaletteController.setLineWidth(preferences.graphLineWidth());
    unitsController.setUnitSystem(preferences.unitSystem());

    settingsTree.getSelectionModel().selectFirst();
  }

  private void configureNavigation() {
    var root = new TreeItem<>(Messages.get("settings_tree_settings"));
    root.setExpanded(true);
    generalItem = new TreeItem<>(Messages.get("settings_tree_general"));
    appearanceItem = new TreeItem<>(Messages.get("settings_tree_appearance"));
    graphPaletteItem = new TreeItem<>(Messages.get("settings_tree_graphs"));
    unitsItem = new TreeItem<>(Messages.get("settings_tree_units"));
    appearanceItem.getChildren().add(graphPaletteItem);
    appearanceItem.setExpanded(true);
    root.getChildren().addAll(generalItem, appearanceItem, unitsItem);

    settingsTree.setRoot(root);
    settingsTree.setShowRoot(false);

    settingsTree.getSelectionModel().selectedItemProperty().addListener(
        (observable, oldItem, newItem) -> {
          if (newItem != null) {
            showPage(newItem);
          }
        });
  }

  private void loadPages() {
    try {
      var generalLoader = new FXMLLoader(getClass().getResource(
          "/org/enclosurefx/ui/settings/GeneralPane.fxml"), Messages.bundle());
      generalPane = generalLoader.load();
      generalController = generalLoader.getController();

      var appearanceLoader = new FXMLLoader(getClass().getResource(
          "/org/enclosurefx/ui/settings/AppearancePane.fxml"), Messages.bundle());
      appearancePane = appearanceLoader.load();
      appearanceController = appearanceLoader.getController();

      var graphLoader = new FXMLLoader(getClass().getResource(
          "/org/enclosurefx/ui/settings/GraphPalettePane.fxml"), Messages.bundle());
      graphPalettePane = graphLoader.load();
      graphPaletteController = graphLoader.getController();

      var unitsLoader = new FXMLLoader(getClass().getResource(
          "/org/enclosurefx/ui/settings/UnitsPane.fxml"), Messages.bundle());
      unitsPane = unitsLoader.load();
      unitsController = unitsLoader.getController();

    } catch (IOException e) {
      throw new IllegalStateException("Could not load application settings pages", e);
    }
  }

  private void showPage(TreeItem<String> page) {
    if (page == generalItem) {
      contentPane.getChildren().setAll(generalPane);
    } else if (page == appearanceItem) {
      contentPane.getChildren().setAll(appearancePane);
    } else if (page == graphPaletteItem) {
      contentPane.getChildren().setAll(graphPalettePane);
    } else if (page == unitsItem) {
      contentPane.getChildren().setAll(unitsPane);
    }
  }

  @Override
  protected boolean applyPreferences() {
    var preferences = new ApplicationPreferences(
        appearanceController.appearance(), unitsController.unitSystem(),
        graphPaletteController.palette(), settingsService.preferences().linePalette(),
        graphPaletteController.lineWidth(), generalController.openRecentWorkspaceOnStartup(),
        generalController.calculationPrecision());
    if (!preferences.equals(settingsService.preferences())) {
      try {
        settingsService.updatePreferences(preferences);
      } catch (RuntimeException failure) {
        var alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(stage);
        alert.setTitle(Messages.get("settings_save_error_title"));
        alert.setHeaderText(Messages.get("settings_save_error_header"));
        Throwable detail = failure;
        while (detail.getCause() != null && detail.getCause() != detail) {
          detail = detail.getCause();
        }
        var reason = detail.getMessage();
        alert.setContentText(Messages.get("settings_save_error_content",
            reason == null || reason.isBlank() ? detail.getClass().getSimpleName() : reason));
        alert.showAndWait();
        return false;
      }
    }
    return true;
  }
}
