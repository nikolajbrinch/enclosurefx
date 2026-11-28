package org.enclosurefx.ui.context;

import org.enclosurefx.ui.actions.ApplicationActions;
import org.enclosurefx.ui.appearance.AppearanceManager;
import org.enclosurefx.ui.units.UnitManager;
import org.enclosurefx.ui.workspace.WorkspaceWindowManager;

public record UiContext(
    AppearanceManager appearanceManager,
    UnitManager unitManager,
    ApplicationActions applicationActions,
    WorkspaceWindowManager workspaceWindowManager
) {
}
