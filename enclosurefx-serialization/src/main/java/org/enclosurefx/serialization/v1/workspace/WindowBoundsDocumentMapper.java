package org.enclosurefx.serialization.v1.workspace;

import org.enclosurefx.workspace.WindowBounds;

public final class WindowBoundsDocumentMapper {

  public WindowBoundsDocument toDocument(WindowBounds bounds) {
    if (bounds == null) {
      return null;
    }

    return new WindowBoundsDocument(
        bounds.x(),
        bounds.y(),
        bounds.width(),
        bounds.height()
    );
  }

  public WindowBounds fromDocument(WindowBoundsDocument document) {
    if (document == null) {
      return null;
    }

    return new WindowBounds(
        document.x(),
        document.y(),
        document.width(),
        document.height()
    );
  }
}
