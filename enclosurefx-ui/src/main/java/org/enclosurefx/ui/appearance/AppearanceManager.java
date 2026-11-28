package org.enclosurefx.ui.appearance;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.Set;
import javafx.application.ColorScheme;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import org.enclosurefx.application.settings.Appearance;

public final class AppearanceManager {

  private final Set<Scene> scenes = Collections.newSetFromMap(new IdentityHashMap<>());

  private Appearance appearance = Appearance.SYSTEM;

  private static final String STYLESHEET = Objects.requireNonNull(
      AppearanceManager.class.getResource("/org/enclosurefx/ui/enclosurefx.css")).toExternalForm();

  private static final String MACOS_STYLESHEET =
      System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("mac")
          ? Objects.requireNonNull(AppearanceManager.class.getResource(
              "/org/enclosurefx/ui/enclosurefx-macos.css")).toExternalForm()
          : null;

  public void register(Scene scene) {
    scenes.add(scene);

    if (!scene.getStylesheets().contains(STYLESHEET)) {
      scene.getStylesheets().add(STYLESHEET);
    }
    if (MACOS_STYLESHEET != null && !scene.getStylesheets().contains(MACOS_STYLESHEET)) {
      scene.getStylesheets().add(MACOS_STYLESHEET);
    }

    apply(scene);
  }

  public void unregister(Scene scene) {
    scenes.remove(scene);
  }

  public void setAppearance(Appearance appearance) {
    this.appearance = appearance;
    scenes.forEach(this::apply);
  }

  private void apply(Scene scene) {
    scene.getPreferences().setColorScheme(switch (appearance) {
      case LIGHT -> ColorScheme.LIGHT;
      case DARK -> ColorScheme.DARK;
      case SYSTEM -> null;
    });

    var effectiveScheme = scene.getPreferences().getColorScheme();

    scene.setFill(effectiveScheme == ColorScheme.DARK ? Color.web("#242424") : Color.web("#f4f4f4"));
  }
}
