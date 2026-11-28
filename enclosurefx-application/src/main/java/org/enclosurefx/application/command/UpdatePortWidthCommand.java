package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.port.RectangularPortGeometry;
import org.enclosurefx.workspace.Workspace;

public record UpdatePortWidthCommand(LoudspeakerDesignId designId, ParameterValue<Length> width) implements HistoryCommand {
  public UpdatePortWidthCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(width);
  }
}
