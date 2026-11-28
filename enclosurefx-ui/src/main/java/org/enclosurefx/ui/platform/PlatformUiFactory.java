package org.enclosurefx.ui.platform;

import org.enclosurefx.application.platform.OperatingSystem;
import org.enclosurefx.ui.platform.macos.MacOsPlatformUi;

public final class PlatformUiFactory {

  private PlatformUiFactory() {
  }

  public static PlatformUi getPlatformUi() {
    return switch (OperatingSystem.current()) {
      case MACOS -> new MacOsPlatformUi();
      case WINDOWS, LINUX -> throw new UnsupportedOperationException();
    };
  }
}
