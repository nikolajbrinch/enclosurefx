package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.WallAdjacentTermination;
import org.enclosurefx.workspace.Workspace;

public record UpdatePortInletWallCountCommand(LoudspeakerDesignId designId, int wallCount) implements HistoryCommand {
  public UpdatePortInletWallCountCommand {
    Objects.requireNonNull(designId);
  }
}
