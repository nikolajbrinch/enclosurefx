package org.enclosurefx.application.command;

import java.util.ArrayList;
import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.workspace.Workspace;

/** Add a design as one workspace-level operation. */
public record AddDesignCommand(LoudspeakerDesign design) implements HistoryCommand {
  public AddDesignCommand {
    Objects.requireNonNull(design);
  }
}
