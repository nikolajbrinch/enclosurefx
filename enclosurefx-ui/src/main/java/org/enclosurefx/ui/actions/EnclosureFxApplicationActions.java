package org.enclosurefx.ui.actions;

import org.enclosurefx.ui.settings.SettingsDialog;

public final class EnclosureFxApplicationActions implements ApplicationActions {

  private final SettingsDialog settingsDialog;
  private Runnable onQuit = () -> { throw new IllegalStateException("Quit not configured"); };

  public EnclosureFxApplicationActions(SettingsDialog settingsDialog) {
    this.settingsDialog = settingsDialog;
  }

  @Override
  public void showSettings() {
    settingsDialog.show();
  }

  @Override
  public void showAbout() {
    // TODO about dialog
  }

  public void setOnQuit(Runnable action) {
    onQuit = java.util.Objects.requireNonNull(action);
  }

  @Override
  public void quit() {
    onQuit.run();
  }
}
