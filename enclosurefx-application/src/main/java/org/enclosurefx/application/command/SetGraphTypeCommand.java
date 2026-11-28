package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.workspace.graph.GraphType;

public record SetGraphTypeCommand(int slotIndex, GraphType graphType)
    implements HistoryCommand {
  public SetGraphTypeCommand {
    Objects.requireNonNull(graphType);
  }
}
