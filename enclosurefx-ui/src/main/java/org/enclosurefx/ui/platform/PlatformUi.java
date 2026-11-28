package org.enclosurefx.ui.platform;

import org.enclosurefx.ui.menu.MenuBarConfigurer;

public interface PlatformUi {

  void configure();

  MenuBarConfigurer menuBarConfigurer();
}
