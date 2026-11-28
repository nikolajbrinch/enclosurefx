package org.enclosurefx.application.settings;

public interface ApplicationSettingsStore {

  ApplicationSettings load();

  void save(ApplicationSettings settings);
}
