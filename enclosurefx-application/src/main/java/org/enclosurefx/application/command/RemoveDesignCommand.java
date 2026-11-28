package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;

/** Remove one design and its workspace selection references atomically. */
public record RemoveDesignCommand(LoudspeakerDesignId designId) implements HistoryCommand {
  public RemoveDesignCommand {
    Objects.requireNonNull(designId);
  }
}
