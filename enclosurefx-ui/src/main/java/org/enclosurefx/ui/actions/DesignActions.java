package org.enclosurefx.ui.actions;

import org.enclosurefx.application.command.WorkspaceCommand;

public interface DesignActions {

  void execute(WorkspaceCommand command);

  void chooseDriver();

  void configureDriver();
}
