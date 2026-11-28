package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.PortInletTermination;
import org.enclosurefx.workspace.Workspace;

public record UpdatePortInletTerminationCommand(LoudspeakerDesignId designId, PortInletTermination inlet) implements HistoryCommand {
  public UpdatePortInletTerminationCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(inlet);
  }
}
