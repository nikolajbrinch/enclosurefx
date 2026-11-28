package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.workspace.WindowBounds;

/** Persisted window geometry, not an undoable design edit. */
public record SetWindowBoundsCommand(WindowBounds bounds) implements WorkspaceCommand {
  public SetWindowBoundsCommand {
    Objects.requireNonNull(bounds);
  }
}
