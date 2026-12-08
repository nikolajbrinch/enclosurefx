package org.enclosurefx.app;

import java.util.Objects;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.enclosurefx.application.context.ApplicationContext;

/** Synchronous shutdown with a non-throwing JavaFX stop boundary. */
final class ApplicationShutdown {

  private static final Logger LOG = LogManager.getLogger(ApplicationShutdown.class);

  private ApplicationShutdown() {
  }

  static void close(ApplicationContext context) {
    close(context::close, failure -> LOG.error("Could not close application resources", failure));
  }

  /**
   * Small JavaFX-independent seam for testing shutdown error reporting.
   * The close attempt remains synchronous on the calling thread.
   */
  static void close(Runnable close, java.util.function.Consumer<RuntimeException> reportFailure) {
    Objects.requireNonNull(close);
    Objects.requireNonNull(reportFailure);
    try {
      close.run();
    } catch (RuntimeException failure) {
      reportFailure.accept(failure);
    }
  }
}
