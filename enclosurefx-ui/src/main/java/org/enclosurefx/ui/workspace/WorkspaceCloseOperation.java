package org.enclosurefx.ui.workspace;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import org.enclosurefx.application.workspace.WorkspaceSession;

/** Close decision independent of JavaFX, so failed saves cannot silently discard edits. */
final class WorkspaceCloseOperation {
  private WorkspaceCloseOperation() {}

  static boolean canClose(WorkspaceSession session,
      Supplier<SaveChangesResult> confirm, BooleanSupplier save) {
    Objects.requireNonNull(session);
    Objects.requireNonNull(confirm);
    Objects.requireNonNull(save);
    if (!session.dirty()) {
      return true;
    }

    return switch (Objects.requireNonNull(confirm.get())) {
      case SAVE -> save.getAsBoolean() && !session.dirty();
      case DISCARD -> true;
      case CANCEL -> false;
    };
  }
}
