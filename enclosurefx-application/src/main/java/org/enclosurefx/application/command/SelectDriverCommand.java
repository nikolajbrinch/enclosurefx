package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.loudspeaker.DriverSelection;
import org.enclosurefx.workspace.Workspace;

public record SelectDriverCommand(LoudspeakerDesignId designId, DriverSelection driver) implements HistoryCommand {
  public SelectDriverCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(driver);
  }
}
