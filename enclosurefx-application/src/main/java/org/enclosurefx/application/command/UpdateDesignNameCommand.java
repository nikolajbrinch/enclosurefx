package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.Workspace;

public record UpdateDesignNameCommand(LoudspeakerDesignId designId, String name)
    implements HistoryCommand {
  public UpdateDesignNameCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(name);
  }
}
