package org.enclosurefx.application.workspace;

import java.util.List;
import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;

/** Snapshot plus stable history label and originating command type (for diagnostics). */
public record DesignRevision(List<LoudspeakerDesign> designs, String actionKey, String commandType) {
  public DesignRevision {
    designs = List.copyOf(Objects.requireNonNull(designs));
    Objects.requireNonNull(actionKey);
    Objects.requireNonNull(commandType);
  }

  /** Initial snapshot without a user command. */
  public DesignRevision(List<LoudspeakerDesign> designs, String actionKey) {
    this(designs, actionKey, "");
  }
}
