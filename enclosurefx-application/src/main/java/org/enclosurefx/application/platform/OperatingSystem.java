package org.enclosurefx.application.platform;

import java.util.Locale;

public enum OperatingSystem {
  MACOS, WINDOWS, LINUX;

  private static final OperatingSystem OS = os();

  private static OperatingSystem os() {
    var os = System.getProperty("os.name").toLowerCase(Locale.ROOT);

    if (os.contains("mac")) {
      return MACOS;
    }

    if (os.contains("win")) {
      return WINDOWS;
    }

    if (os.contains("linux")) {
      return LINUX;
    }

    throw new UnsupportedOperationException("Unsupported operating system: " + os);
  }

  public static OperatingSystem current() {
    return OS;
  }

}
