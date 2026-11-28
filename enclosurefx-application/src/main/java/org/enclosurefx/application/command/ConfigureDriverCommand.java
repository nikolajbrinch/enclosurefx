package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.loudspeaker.DriverConfiguration;
import org.enclosurefx.workspace.Workspace;

public record ConfigureDriverCommand(LoudspeakerDesignId designId, DriverConfiguration configuration) implements HistoryCommand {
  public ConfigureDriverCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(configuration);
  }
}
