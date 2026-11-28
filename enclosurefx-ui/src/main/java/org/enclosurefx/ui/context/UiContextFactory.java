package org.enclosurefx.ui.context;

import org.enclosurefx.application.context.ApplicationContext;
import org.enclosurefx.ui.actions.EnclosureFxApplicationActions;
import org.enclosurefx.ui.appearance.AppearanceManager;
import org.enclosurefx.ui.platform.PlatformUi;
import org.enclosurefx.ui.platform.javafx.JavaFxWorkspaceFileDialogs;
import org.enclosurefx.ui.settings.SettingsDialog;
import org.enclosurefx.ui.window.DialogWindowManager;
import org.enclosurefx.ui.workspace.WorkspaceWindowManager;
import org.enclosurefx.ui.units.UnitManager;

public final class UiContextFactory {

  private UiContextFactory() {
  }

  public static UiContext create(ApplicationContext applicationContext, PlatformUi platformUi) {
    var settingsService = applicationContext.applicationSettingsService();

    var appearanceManager = new AppearanceManager();
    var dialogWindowManager = new DialogWindowManager(appearanceManager);
    var unitManager = new UnitManager(settingsService.preferences().unitSystem());

    appearanceManager.setAppearance(settingsService.preferences().appearance());

    settingsService.addPreferencesListener(preferences -> appearanceManager.setAppearance(preferences.appearance()));

    settingsService.addPreferencesListener(preferences -> unitManager.setUnitSystem(preferences.unitSystem()));

    var settingsDialog = new SettingsDialog(settingsService, dialogWindowManager);

    var applicationActions = new EnclosureFxApplicationActions(settingsDialog);

    var workspaceWindowManager = new WorkspaceWindowManager(applicationContext, new JavaFxWorkspaceFileDialogs(), applicationActions,
        appearanceManager, unitManager, dialogWindowManager, platformUi.menuBarConfigurer());
    applicationActions.setOnQuit(workspaceWindowManager::quit);

    return new UiContext(appearanceManager, unitManager, applicationActions, workspaceWindowManager);
  }
}
