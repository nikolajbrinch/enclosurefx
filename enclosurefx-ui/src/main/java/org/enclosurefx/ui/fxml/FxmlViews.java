package org.enclosurefx.ui.fxml;

import java.io.IOException;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.function.Supplier;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import org.enclosurefx.ui.i18n.Messages;

/** Consistent FXML resource loading with typed controllers. */
public final class FxmlViews {
  private FxmlViews() {
  }

  public static <C> FxmlView<Parent, C> load(
      Class<?> owner, String resource, Class<C> controllerType) throws IOException {
    return load(owner, resource, controllerType, Messages.bundle());
  }

  public static <C> FxmlView<Parent, C> load(
      Class<?> owner, String resource, Class<C> controllerType, ResourceBundle bundle)
      throws IOException {
    Objects.requireNonNull(controllerType, "controllerType");
    var loader = loader(owner, resource, bundle);
    return load(loader, () -> controllerType.cast(Objects.requireNonNull(
        loader.getController(), "FXML has no controller: " + resource)));
  }

  public static <C> FxmlView<Parent, C> loadWithController(
      Class<?> owner, String resource, C controller) throws IOException {
    return loadWithController(owner, resource, controller, Messages.bundle());
  }

  public static <C> FxmlView<Parent, C> loadWithController(
      Class<?> owner, String resource, C controller, ResourceBundle bundle)
      throws IOException {
    var loader = loader(owner, resource, bundle);
    loader.setController(Objects.requireNonNull(controller, "controller"));
    return load(loader, () -> controller);
  }

  private static <C> FxmlView<Parent, C> load(FXMLLoader loader, Supplier<C> controller)
      throws IOException {
    Parent root = loader.load();
    return new FxmlView<>(root, controller.get());
  }

  private static FXMLLoader loader(Class<?> owner, String resource, ResourceBundle bundle) {
    var url = Objects.requireNonNull(owner, "owner").getResource(
        Objects.requireNonNull(resource, "resource"));
    return new FXMLLoader(Objects.requireNonNull(url, "FXML resource not found: " + resource),
        bundle);
  }
}
