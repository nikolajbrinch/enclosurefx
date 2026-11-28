package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.enclosure.EnclosureLossMode;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;

/** Choose whether an enclosure uses Qb or the individual loss mechanisms. */
public record UpdateEnclosureLossModeCommand(LoudspeakerDesignId designId, EnclosureLossMode mode)
    implements HistoryCommand {
  public UpdateEnclosureLossModeCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(mode);
  }
}
