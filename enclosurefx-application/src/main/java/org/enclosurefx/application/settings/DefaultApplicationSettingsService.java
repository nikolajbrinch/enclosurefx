package org.enclosurefx.application.settings;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class DefaultApplicationSettingsService
    implements ApplicationSettingsService {

  private static final int MAX_RECENT_WORKSPACES = 10;

  private final ApplicationSettingsStore store;
  private ApplicationSettings settings;

  private final List<Consumer<ApplicationPreferences>> preferencesListeners =
      new ArrayList<>();

  public DefaultApplicationSettingsService(ApplicationSettingsStore store) {
    this.store = store;
    this.settings = store.load();
  }

  @Override
  public ApplicationPreferences preferences() {
    return settings.preferences();
  }

  @Override
  public ApplicationState state() {
    return settings.state();
  }

  @Override
  public void updatePreferences(ApplicationPreferences preferences) {
    settings = new ApplicationSettings(
        preferences,
        settings.state()
    );

    save();

    preferencesListeners.forEach(
        listener -> listener.accept(preferences)
    );
  }

  @Override
  public void addPreferencesListener(
      Consumer<ApplicationPreferences> listener
  ) {
    preferencesListeners.add(listener);
  }

  @Override
  public List<Path> recentWorkspaces() {
    return settings.state().recentWorkspaces();
  }

  @Override
  public void addRecentWorkspace(Path path) {
    var normalized = path.toAbsolutePath().normalize();

    var recent = new ArrayList<>(
        settings.state().recentWorkspaces()
    );

    recent.remove(normalized);
    recent.addFirst(normalized);

    if (recent.size() > MAX_RECENT_WORKSPACES) {
      recent = new ArrayList<>(
          recent.subList(0, MAX_RECENT_WORKSPACES)
      );
    }

    updateState(new ApplicationState(recent));
  }

  @Override
  public void removeRecentWorkspace(Path path) {
    var normalized = path.toAbsolutePath().normalize();
    var recent = new ArrayList<>(settings.state().recentWorkspaces());
    if (recent.removeIf(entry -> entry.toAbsolutePath().normalize().equals(normalized))) {
      updateState(new ApplicationState(recent));
    }
  }

  @Override
  public void clearRecentWorkspaces() {
    updateState(new ApplicationState(List.of()));
  }

  private void updateState(ApplicationState state) {
    settings = new ApplicationSettings(
        settings.preferences(),
        state
    );

    save();
  }

  private void save() {
    store.save(settings);
  }
}
