package org.enclosurefx.application.tools.importing;

import java.util.List;

public final class BundledDriverMaintenance {

  private final List<DriverBootstrap> bootstraps;
  private final DriverSanitizer sanitizer;

  public BundledDriverMaintenance(
      List<DriverBootstrap> bootstraps,
      DriverSanitizer sanitizer
  ) {
    this.bootstraps = List.copyOf(bootstraps);
    this.sanitizer = sanitizer;
  }

  public void initialize()
      throws Exception {

    for (var bootstrap : bootstraps) {
      bootstrap.initialize();
    }

    sanitizer.sanitize();
  }
}
