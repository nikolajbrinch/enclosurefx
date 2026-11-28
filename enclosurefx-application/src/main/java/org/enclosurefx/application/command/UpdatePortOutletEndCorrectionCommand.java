package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.EndCorrectionCoefficient;
import org.enclosurefx.domain.port.FlaredTermination;
import org.enclosurefx.domain.port.UserDefinedTermination;
import org.enclosurefx.workspace.Workspace;

public record UpdatePortOutletEndCorrectionCommand(LoudspeakerDesignId designId, EndCorrectionCoefficient coefficient) implements HistoryCommand {
  public UpdatePortOutletEndCorrectionCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(coefficient);
  }
}
