package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.PortOutletTermination;
import org.enclosurefx.workspace.Workspace;

public record UpdatePortOutletTerminationCommand(LoudspeakerDesignId designId, PortOutletTermination outlet) implements HistoryCommand {
  public UpdatePortOutletTerminationCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(outlet);
  }
}
