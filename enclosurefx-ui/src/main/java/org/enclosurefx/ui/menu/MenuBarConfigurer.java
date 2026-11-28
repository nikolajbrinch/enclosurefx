package org.enclosurefx.ui.menu;

import org.enclosurefx.ui.actions.ApplicationActions;
import org.enclosurefx.ui.actions.WindowActions;

public interface MenuBarConfigurer {

  void configure(MenuBarController controller, WindowActions windowActions, ApplicationActions applicationActions);
}
