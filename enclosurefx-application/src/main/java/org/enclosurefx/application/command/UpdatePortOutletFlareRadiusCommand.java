package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.port.FlaredTermination;
import org.enclosurefx.workspace.Workspace;

public record UpdatePortOutletFlareRadiusCommand(LoudspeakerDesignId designId, ParameterValue<Length> radius) implements HistoryCommand {
  public UpdatePortOutletFlareRadiusCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(radius);
  }
}
