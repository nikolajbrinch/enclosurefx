package org.enclosurefx.application.settings;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;


public interface ApplicationSettingsService {

  ApplicationPreferences preferences();

  ApplicationState state();

  void updatePreferences(ApplicationPreferences preferences);

  List<Path> recentWorkspaces();

  void addRecentWorkspace(Path path);

  void removeRecentWorkspace(Path path);

  void clearRecentWorkspaces();

  void addPreferencesListener(
      Consumer<ApplicationPreferences> listener
  );
}
