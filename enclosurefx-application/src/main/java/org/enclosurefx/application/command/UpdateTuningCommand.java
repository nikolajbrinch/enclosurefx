package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.workspace.Workspace;

/** Carries tuning and an optional already-derived port length as one change. */
public record UpdateTuningCommand(
    LoudspeakerDesignId designId,
    ParameterValue<Frequency> tuning) implements HistoryCommand {
  public UpdateTuningCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(tuning);
  }
}
