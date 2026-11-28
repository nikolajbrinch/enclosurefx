package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.Workspace;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.parameter.ParameterValue;

public record UpdateQaCommand(LoudspeakerDesignId designId, ParameterValue<QFactor> qa)
    implements HistoryCommand {
  public UpdateQaCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(qa);
  }
}
