package org.enclosurefx.application.command;

import java.util.Objects;
import java.util.Set;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;

/** Persistent selection state, intentionally not an undo history step. */
public record SetDesignSelectionCommand(LoudspeakerDesignId activeDesignId,
    Set<LoudspeakerDesignId> checkedDesignIds) implements WorkspaceCommand {
  public SetDesignSelectionCommand {
    checkedDesignIds = Set.copyOf(Objects.requireNonNull(checkedDesignIds));
  }
}
