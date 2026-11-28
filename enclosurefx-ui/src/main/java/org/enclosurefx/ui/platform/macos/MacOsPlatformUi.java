package org.enclosurefx.ui.platform.macos;

import javafx.application.Platform;
import org.enclosurefx.ui.menu.MenuBarConfigurer;
import org.enclosurefx.ui.platform.PlatformUi;
import org.enclosurefx.ui.platform.macos.menu.MacOsMenuBarConfigurer;

public final class MacOsPlatformUi implements PlatformUi {

  private final MenuBarConfigurer menuBarConfigurer = new MacOsMenuBarConfigurer();

  @Override
  public void configure() {
    Platform.setImplicitExit(false);
  }

  @Override
  public MenuBarConfigurer menuBarConfigurer() {
    return menuBarConfigurer;
  }
}
