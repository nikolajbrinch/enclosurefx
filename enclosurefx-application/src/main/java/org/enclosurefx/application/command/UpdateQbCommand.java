package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.QFactor;

/** Change the stored combined-box-loss Q without erasing detailed losses. */
public record UpdateQbCommand(LoudspeakerDesignId designId, ParameterValue<QFactor> qb)
    implements HistoryCommand {
  public UpdateQbCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(qb);
  }
}
