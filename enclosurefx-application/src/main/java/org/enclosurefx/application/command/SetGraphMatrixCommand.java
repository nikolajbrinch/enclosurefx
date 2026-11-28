package org.enclosurefx.application.command;

import java.util.Objects;
import org.enclosurefx.workspace.graph.GraphMatrix;

public record SetGraphMatrixCommand(GraphMatrix matrix) implements WorkspaceCommand {
  public SetGraphMatrixCommand {
    Objects.requireNonNull(matrix);
  }
}
