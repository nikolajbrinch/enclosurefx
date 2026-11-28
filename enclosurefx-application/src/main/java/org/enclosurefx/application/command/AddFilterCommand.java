package org.enclosurefx.application.command;

import java.util.ArrayList;
import java.util.Objects;
import org.enclosurefx.domain.filter.FilterEntry;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.Workspace;

public record AddFilterCommand(LoudspeakerDesignId designId, FilterEntry entry) implements HistoryCommand {
  public AddFilterCommand { Objects.requireNonNull(designId); Objects.requireNonNull(entry); }
}
