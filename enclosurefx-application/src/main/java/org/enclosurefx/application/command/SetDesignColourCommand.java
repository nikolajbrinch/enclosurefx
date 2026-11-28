package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.graph.DesignColourSlot;

public record SetDesignColourCommand(LoudspeakerDesignId designId, DesignColourSlot colourSlot)
    implements HistoryCommand {
  public SetDesignColourCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(colourSlot);
  }
}
