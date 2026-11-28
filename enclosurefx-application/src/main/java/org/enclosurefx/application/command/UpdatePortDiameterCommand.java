package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.workspace.Workspace;

public record UpdatePortDiameterCommand(LoudspeakerDesignId designId, ParameterValue<Length> diameter) implements HistoryCommand {
  public UpdatePortDiameterCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(diameter);
  }
}
