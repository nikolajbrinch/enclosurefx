package org.enclosurefx.application.settings;

import java.nio.file.Path;
import java.util.List;

public record ApplicationState(List<Path> recentWorkspaces) {

  public ApplicationState {
    recentWorkspaces = recentWorkspaces == null ? List.of() : List.copyOf(recentWorkspaces);
  }

  public static ApplicationState defaults() {
    return new ApplicationState(List.of());
  }
}
