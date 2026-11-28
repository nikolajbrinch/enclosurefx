package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.workspace.WorkspacePreferences;

public record SetWorkspacePreferencesCommand(WorkspacePreferences preferences)
    implements HistoryCommand {
  public SetWorkspacePreferencesCommand {
    Objects.requireNonNull(preferences);
  }
}
