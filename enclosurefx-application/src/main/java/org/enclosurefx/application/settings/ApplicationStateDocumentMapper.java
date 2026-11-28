package org.enclosurefx.application.settings;

import java.nio.file.Path;

public final class ApplicationStateDocumentMapper {

  public ApplicationStateDocument toDocument(ApplicationState state) {
    return new ApplicationStateDocument(
        state.recentWorkspaces().stream()
            .map(Path::toString)
            .toList()
    );
  }

  public ApplicationState fromDocument(ApplicationStateDocument document) {
    if (document == null) {
      return ApplicationState.defaults();
    }

    if (document.recentWorkspaces() == null) {
      return ApplicationState.defaults();
    }

    return new ApplicationState(
        document.recentWorkspaces().stream()
            .map(Path::of)
            .toList()
    );
  }
}
