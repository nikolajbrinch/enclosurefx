package org.enclosurefx.ui.fxml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.ListResourceBundle;
import org.enclosurefx.ui.design.FxmlFixtureController;
import org.junit.jupiter.api.Test;

final class FxmlViewsTest {
  private static final ListResourceBundle BUNDLE = new ListResourceBundle() {
    @Override
    protected Object[][] getContents() {
      return new Object[][] {{"fixture_title", "Loaded from bundle"}};
    }
  };

  @Test
  void loadsFxmlDeclaredControllerWithBundle() throws IOException {
    var view = FxmlViews.load(getClass(), "Implicit.fxml", FxmlFixtureController.class, BUNDLE);

    assertEquals("Loaded from bundle", view.root().getId());
    assertSame(view.root(), view.controller().content());
  }

  @Test
  void loadsExplicitControllerWithBundle() throws IOException {
    var controller = new FxmlFixtureController();
    var view = FxmlViews.loadWithController(getClass(), "Explicit.fxml", controller, BUNDLE);

    assertSame(controller, view.controller());
    assertSame(view.root(), controller.content());
    assertEquals("Loaded from bundle", view.root().getId());
  }

  @Test
  void supportsLoadingWithoutResourceBundle() throws IOException {
    var controller = new FxmlFixtureController();
    var view = FxmlViews.loadWithController(getClass(), "NoBundle.fxml", controller, null);

    assertNotNull(view.root());
    assertEquals("plain", view.root().getId());
    assertSame(view.root(), controller.content());
  }

  @Test
  void rejectsIncorrectControllerType() {
    assertThrows(ClassCastException.class,
        () -> FxmlViews.load(getClass(), "Implicit.fxml", String.class, BUNDLE));
  }

  @Test
  void reportsMissingFxmlResource() {
    assertThrows(NullPointerException.class,
        () -> FxmlViews.load(getClass(), "Missing.fxml", FxmlFixtureController.class, BUNDLE));
  }
}
