package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.Workspace;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.domain.parameter.ParameterValue;

public record UpdateEnclosureVolumeCommand(LoudspeakerDesignId designId, ParameterValue<Volume> volume)
    implements HistoryCommand {
  public UpdateEnclosureVolumeCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(volume);
  }
}
