package org.enclosurefx.ui.platform;

import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import org.enclosurefx.workspace.WindowBounds;

public final class WorkspaceWindowBoundsResolver {

  private static final double INITIAL_SIZE_FACTOR = 6.0 / 8.0;

  private WorkspaceWindowBoundsResolver() {
  }

  public static WindowBounds resolve(WindowBounds saved) {
    var screen = screenFor(saved);

    var visualBounds = screen.getVisualBounds();

    if (saved == null || doesNotFit(saved, visualBounds)) {
      return defaultBounds(visualBounds);
    }

    return saved;
  }

  private static Screen screenFor(WindowBounds bounds) {
    if (bounds == null) {
      return Screen.getPrimary();
    }

    var screens = Screen.getScreensForRectangle(bounds.x(), bounds.y(), bounds.width(), bounds.height());

    return screens.isEmpty() ? Screen.getPrimary() : screens.getFirst();
  }

  private static boolean doesNotFit(WindowBounds bounds, Rectangle2D screen) {
    return bounds.x() < screen.getMinX() || bounds.y() < screen.getMinY() || bounds.x() + bounds.width() > screen.getMaxX()
        || bounds.y() + bounds.height() > screen.getMaxY();
  }

  private static WindowBounds defaultBounds(Rectangle2D screen) {
    var width = screen.getWidth() * INITIAL_SIZE_FACTOR;

    var height = screen.getHeight() * INITIAL_SIZE_FACTOR;

    var x = screen.getMinX() + (screen.getWidth() - width) / 2.0;

    var y = screen.getMinY() + (screen.getHeight() - height) / 2.0;

    return new WindowBounds(x, y, width, height);
  }
}
