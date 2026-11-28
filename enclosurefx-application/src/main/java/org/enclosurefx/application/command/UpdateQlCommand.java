package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.workspace.Workspace;

public record UpdateQlCommand(LoudspeakerDesignId designId, ParameterValue<QFactor> ql) implements HistoryCommand {
  public UpdateQlCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(ql);
  }
}
