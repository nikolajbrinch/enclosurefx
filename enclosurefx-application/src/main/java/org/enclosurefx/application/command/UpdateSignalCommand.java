package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.signal.Signal;
import org.enclosurefx.workspace.Workspace;

public record UpdateSignalCommand(LoudspeakerDesignId designId, ParameterValue<Signal> signal)
    implements HistoryCommand {
  public UpdateSignalCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(signal);
  }
}
