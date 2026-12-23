package org.enclosurefx.platform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import org.junit.jupiter.api.Test;

final class ExceptionsTest {

  @Test
  void returnsTheOriginalThrowableWhenThereIsNoCause() {
    var failure = new IllegalArgumentException("invalid");

    assertSame(failure, Exceptions.rootCause(failure));
    assertEquals("invalid", Exceptions.reason(failure));
  }

  @Test
  void usesTheDeepestCauseEvenWhenItIsChecked() {
    var root = new IOException("disk full");
    var failure = new IllegalStateException("save failed",
        new RuntimeException("wrapped", root));

    assertSame(root, Exceptions.rootCause(failure));
    assertEquals("disk full", Exceptions.reason(failure));
  }

  @Test
  void fallsBackToExceptionClassNameForMissingOrBlankMessages() {
    assertEquals("IOException", Exceptions.reason(new IOException()));
    assertEquals("IllegalArgumentException",
        Exceptions.reason(new IllegalArgumentException("   ")));
  }

  @Test
  void stopsAtTheLastDistinctThrowableInACyclicCauseChain() {
    var first = new IllegalStateException("first");
    var second = new IllegalArgumentException("second");
    first.initCause(second);
    second.initCause(first);

    assertSame(second, Exceptions.rootCause(first));
    assertEquals("second", Exceptions.reason(first));
  }

  @Test
  void rejectsNull() {
    assertThrows(NullPointerException.class, () -> Exceptions.rootCause(null));
    assertThrows(NullPointerException.class, () -> Exceptions.reason(null));
  }

  @Test
  void containsCauseMatchesAnyCauseIncludingTheOuterException() {
    var failure = new IllegalStateException("save", new IOException("disk full"));

    assertEquals(true, Exceptions.containsCause(failure, IllegalStateException.class));
    assertEquals(true, Exceptions.containsCause(failure, IOException.class));
    assertEquals(false, Exceptions.containsCause(failure, IllegalArgumentException.class));
  }

  @Test
  void containsCauseHandlesNullAndCyclicChains() {
    var first = new IllegalStateException("first");
    var second = new IllegalArgumentException("second");
    first.initCause(second);
    second.initCause(first);

    assertEquals(true, Exceptions.containsCause(first, IllegalArgumentException.class));
    assertEquals(false, Exceptions.containsCause(first, IOException.class));
    assertEquals(false, Exceptions.containsCause(null, IOException.class));
    assertThrows(NullPointerException.class,
        () -> Exceptions.containsCause(first, null));
  }
}
