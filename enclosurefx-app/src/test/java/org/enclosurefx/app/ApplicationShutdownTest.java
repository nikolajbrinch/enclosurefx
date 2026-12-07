package org.enclosurefx.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

/** Verify the JavaFX-independent error boundary used by Application.stop(). */
final class ApplicationShutdownTest {

  @Test
  void shutdownFailureIsReportedWithoutPropagatingToJavaFx() {
    var failure = new IllegalStateException("simulated database failure");
    var reported = new AtomicReference<RuntimeException>();

    ApplicationShutdown.close(() -> {
      throw failure;
    }, reported::set);

    assertSame(failure, reported.get());
  }

  @Test
  void successfulShutdownDoesNotReportFailure() {
    var closed = new AtomicBoolean();
    var reported = new AtomicBoolean();

    ApplicationShutdown.close(() -> closed.set(true), failure -> reported.set(true));

    assertTrue(closed.get());
    assertEquals(false, reported.get());
  }
}
