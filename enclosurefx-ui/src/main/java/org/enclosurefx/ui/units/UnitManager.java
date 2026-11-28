package org.enclosurefx.ui.units;

import java.util.Objects;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Scene;
import org.enclosurefx.application.settings.UnitSystem;

/**
 * Application-wide, observable display units. Scene registration gives
 * QuantityField instances access without controller-level field traversal.
 */
public final class UnitManager {

  private static final Object SCENE_KEY = new Object();

  private final ObjectProperty<UnitProfile> profile =
      new SimpleObjectProperty<>(this, "profile", UnitProfile.METRIC_MM);

  public UnitManager() {
  }

  public UnitManager(UnitSystem initial) {
    setUnitSystem(initial);
  }

  public ReadOnlyObjectProperty<UnitProfile> profileProperty() {
    return profile;
  }

  public UnitProfile profile() {
    return profile.get();
  }

  public void setUnitSystem(UnitSystem system) {
    profile.set(UnitProfile.of(Objects.requireNonNull(system)));
  }

  public void register(Scene scene) {
    Objects.requireNonNull(scene).getRoot().getProperties().put(SCENE_KEY, this);
  }

  public void unregister(Scene scene) {
    if (scene != null) {
      scene.getRoot().getProperties().remove(SCENE_KEY, this);
    }
  }

  static UnitManager forScene(Scene scene) {
    if (scene == null) {
      return null;
    }
    var value = scene.getRoot().getProperties().get(SCENE_KEY);
    return value instanceof UnitManager manager ? manager : null;
  }
}
