package org.enclosurefx.application.settings;

public record ApplicationSettings(ApplicationPreferences preferences, ApplicationState state) {

  public ApplicationSettings {
    preferences = preferences == null ? ApplicationPreferences.defaults() : preferences;
    state = state == null ? ApplicationState.defaults() : state;
  }

  public static ApplicationSettings defaults() {
    return new ApplicationSettings(ApplicationPreferences.defaults(), ApplicationState.defaults());
  }
}
