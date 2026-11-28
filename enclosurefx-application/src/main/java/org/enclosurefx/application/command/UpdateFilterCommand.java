package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.filter.FilterEntry;
import org.enclosurefx.domain.filter.FilterId;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.Workspace;

public record UpdateFilterCommand(LoudspeakerDesignId designId, FilterId filterId, Filter filter) implements HistoryCommand {
  public UpdateFilterCommand { Objects.requireNonNull(designId); Objects.requireNonNull(filterId); Objects.requireNonNull(filter); }
}
