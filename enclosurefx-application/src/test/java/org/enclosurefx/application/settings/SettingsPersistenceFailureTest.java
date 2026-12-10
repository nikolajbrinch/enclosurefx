package org.enclosurefx.application.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

final class SettingsPersistenceFailureTest {

  @Test
  void failedRecentWorkspaceWriteDoesNotChangeLiveList() {
    var store = new FailingStore();
    var service = new DefaultApplicationSettingsService(store);
    var path = Path.of("recent.enclosurefx").toAbsolutePath().normalize();

    store.failWrites = true;
    assertThrows(IllegalStateException.class, () -> service.addRecentWorkspace(path));

    assertEquals(List.of(), service.recentWorkspaces());
    assertEquals(List.of(), store.saved.state().recentWorkspaces());
  }

  @Test
  void failedRecentRemovalDoesNotChangeLiveList() {
    var store = new FailingStore();
    var service = new DefaultApplicationSettingsService(store);
    var path = Path.of("recent.enclosurefx").toAbsolutePath().normalize();
    service.addRecentWorkspace(path);

    store.failWrites = true;
    assertThrows(IllegalStateException.class, () -> service.removeRecentWorkspace(path));

    assertEquals(List.of(path), service.recentWorkspaces());
    assertEquals(List.of(path), store.saved.state().recentWorkspaces());
  }

  @Test
  void failedPreferencesWriteLeavesPreferencesUnchangedAndDoesNotNotifyListeners() {
    var store = new FailingStore();
    var service = new DefaultApplicationSettingsService(store);
    var original = service.preferences();
    var notificationCount = new AtomicInteger();
    service.addPreferencesListener(ignored -> notificationCount.incrementAndGet());
    var changed = new ApplicationPreferences(
        original.appearance(), original.unitSystem(), original.graphPalette(),
        original.linePalette(), original.graphLineWidth(),
        !original.openRecentWorkspaceOnStartup(), original.calculationPrecision());

    store.failWrites = true;
    assertThrows(IllegalStateException.class, () -> service.updatePreferences(changed));

    assertSame(original, service.preferences());
    assertEquals(0, notificationCount.get());
    assertEquals(original, store.saved.preferences());

    store.failWrites = false;
    service.updatePreferences(changed);
    assertEquals(changed, service.preferences());
    assertEquals(1, notificationCount.get());
  }

  @Test
  void failingListenerAfterSuccessfulSaveDoesNotBlockOtherListeners() {
    var store = new FailingStore();
    var service = new DefaultApplicationSettingsService(store);
    var original = service.preferences();
    var changed = new ApplicationPreferences(
        original.appearance(), original.unitSystem(), original.graphPalette(),
        original.linePalette(), original.graphLineWidth(),
        !original.openRecentWorkspaceOnStartup(), original.calculationPrecision());
    var notifications = new AtomicInteger();

    service.addPreferencesListener(ignored -> {
      throw new IllegalStateException("listener failed after persistence");
    });
    service.addPreferencesListener(ignored -> notifications.incrementAndGet());

    org.junit.jupiter.api.Assertions.assertDoesNotThrow(() -> service.updatePreferences(changed));

    assertEquals(changed, store.saved.preferences());
    assertEquals(changed, service.preferences());
    assertEquals(1, notifications.get());
  }

  private static final class FailingStore implements ApplicationSettingsStore {
    private ApplicationSettings saved = ApplicationSettings.defaults();
    private boolean failWrites;

    @Override
    public ApplicationSettings load() {
      return saved;
    }

    @Override
    public void save(ApplicationSettings settings) {
      if (failWrites) {
        throw new IllegalStateException("simulated storage error");
      }
      saved = settings;
    }
  }
}
