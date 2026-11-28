package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.graph.DesignLineStyle;

public record SetDesignLineStyleCommand(LoudspeakerDesignId designId, DesignLineStyle lineStyle)
    implements HistoryCommand {
  public SetDesignLineStyleCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(lineStyle);
  }
}
