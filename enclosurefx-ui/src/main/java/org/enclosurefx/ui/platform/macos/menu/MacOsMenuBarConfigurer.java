package org.enclosurefx.ui.platform.macos.menu;

import de.jangassen.MenuToolkit;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import org.enclosurefx.ui.actions.ApplicationActions;
import org.enclosurefx.ui.actions.WindowActions;
import org.enclosurefx.ui.menu.MenuBarConfigurer;
import org.enclosurefx.ui.menu.MenuBarController;
import org.enclosurefx.ui.i18n.Messages;

public final class MacOsMenuBarConfigurer implements MenuBarConfigurer {

  private static final String APPLICATION_NAME = "EnclosureFX";

  @Override
  public void configure(MenuBarController controller, WindowActions windowActions, ApplicationActions applicationActions) {
    controller.configureForMacOs();

    var toolkit = MenuToolkit.toolkit();
    var applicationMenu = new Menu(APPLICATION_NAME);

    var about = toolkit.createAboutMenuItem(APPLICATION_NAME, event -> applicationActions.showAbout());

    var settings = new MenuItem(Messages.get("menu_settings"));
    settings.setAccelerator(new KeyCodeCombination(KeyCode.COMMA, KeyCombination.META_DOWN));
    settings.setOnAction(event -> applicationActions.showSettings());

    var quit = toolkit.createQuitMenuItem(APPLICATION_NAME);
    quit.setOnAction(event -> applicationActions.quit());

    applicationMenu.getItems().addAll(
        about,
        new SeparatorMenuItem(),
        settings,
        new SeparatorMenuItem(),
        toolkit.createHideMenuItem(APPLICATION_NAME),
        toolkit.createHideOthersMenuItem(),
        toolkit.createUnhideAllMenuItem(),
        new SeparatorMenuItem(),
        quit);

    toolkit.setApplicationMenu(applicationMenu);
  }
}
