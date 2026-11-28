package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.workspace.Workspace;

public record UpdatePortLengthCommand(LoudspeakerDesignId designId, ParameterValue<Length> length) implements HistoryCommand {
  public UpdatePortLengthCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(length);
  }
}
