package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.filter.FilterId;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.Workspace;

public record RemoveFilterCommand(LoudspeakerDesignId designId, FilterId filterId) implements HistoryCommand {
  public RemoveFilterCommand { Objects.requireNonNull(designId); Objects.requireNonNull(filterId); }
}
