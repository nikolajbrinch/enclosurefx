package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.workspace.Workspace;

public record UpdateQpCommand(LoudspeakerDesignId designId, ParameterValue<QFactor> qp) implements HistoryCommand {
  public UpdateQpCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(qp);
  }
}
