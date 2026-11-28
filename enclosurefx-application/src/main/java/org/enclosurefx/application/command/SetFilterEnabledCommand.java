package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.filter.FilterId;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.Workspace;

public record SetFilterEnabledCommand(LoudspeakerDesignId designId, FilterId filterId, boolean enabled) implements HistoryCommand {
  public SetFilterEnabledCommand { Objects.requireNonNull(designId); Objects.requireNonNull(filterId); }
}
