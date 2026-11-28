package org.enclosurefx.application.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Regression: a missing recent workspace is removed from persisted settings. */
final class RecentWorkspaceSettingsTest {

  @Test
  void removingRecentWorkspacePersistsWithoutRemovingOtherEntries() {
    var store = new RecordingStore();
    var service = new DefaultApplicationSettingsService(store);
    var removed = Path.of("missing-workspace.enclosurefx").toAbsolutePath().normalize();
    var kept = Path.of("existing-workspace.enclosurefx").toAbsolutePath().normalize();
    service.addRecentWorkspace(removed);
    service.addRecentWorkspace(kept);
    var savesBeforeRemoval = store.saves;

    service.removeRecentWorkspace(removed);

    assertEquals(List.of(kept), service.recentWorkspaces());
    assertEquals(List.of(kept), store.settings.state().recentWorkspaces());
    assertEquals(savesBeforeRemoval + 1, store.saves);
    service.removeRecentWorkspace(removed);
    assertEquals(savesBeforeRemoval + 1, store.saves);
  }

  private static final class RecordingStore implements ApplicationSettingsStore {
    private ApplicationSettings settings = ApplicationSettings.defaults();
    private int saves;

    @Override
    public ApplicationSettings load() {
      return settings;
    }

    @Override
    public void save(ApplicationSettings settings) {
      this.settings = settings;
      saves++;
    }
  }
}
