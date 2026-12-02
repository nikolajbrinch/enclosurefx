package org.enclosurefx.ui.workspace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

class CalculationCompletionsTest {

  @Test
  void successfulCompletionIsPublishedOnDispatcher() {
    var future = new CompletableFuture<String>();
    var callbacks = new ArrayDeque<Runnable>();
    var published = new ArrayList<String>();
    var failures = new ArrayList<Throwable>();

    CalculationCompletions.subscribe(future, () -> true, callbacks::add,
        published::add, failures::add, () -> {});

    future.complete("calculated");
    assertTrue(published.isEmpty());
    callbacks.remove().run();

    assertEquals(List.of("calculated"), published);
    assertTrue(failures.isEmpty());
  }

  @Test
  void exceptionalCompletionIsDeliveredAsFailure() {
    var future = new CompletableFuture<String>();
    var failures = new ArrayList<Throwable>();
    var callbacks = new ArrayDeque<Runnable>();
    var cause = new IllegalStateException("calculation failed");

    CalculationCompletions.subscribe(future, () -> true, callbacks::add,
        value -> { throw new AssertionError("must not publish"); }, failures::add, () -> {});
    future.completeExceptionally(new CompletionException(cause));
    callbacks.remove().run();

    assertEquals(List.of(cause), failures);
  }

  @Test
  void cancelledCurrentExecutionIsReportedButObsoleteCancellationIsIgnored() {
    var current = new AtomicBoolean(true);
    var future = new CompletableFuture<String>();
    var callbacks = new ArrayDeque<Runnable>();
    var failures = new ArrayList<Throwable>();

    CalculationCompletions.subscribe(future, current::get, callbacks::add,
        value -> { throw new AssertionError("must not publish"); }, failures::add, () -> {});
    future.cancel(false);
    current.set(false);
    callbacks.remove().run();
    assertTrue(failures.isEmpty());

    var unexpected = new CompletableFuture<String>();
    CalculationCompletions.subscribe(unexpected, () -> true, callbacks::add,
        value -> { throw new AssertionError("must not publish"); }, failures::add, () -> {});
    unexpected.cancel(false);
    callbacks.remove().run();
    assertInstanceOf(CancellationException.class, failures.getFirst());
  }

  @Test
  void rejectedExecutionIsDeliveredAsFailure() {
    var future = new CompletableFuture<String>();
    var callbacks = new ArrayDeque<Runnable>();
    var failures = new ArrayList<Throwable>();
    var rejected = new RejectedExecutionException("queue full");

    CalculationCompletions.subscribe(future, () -> true, callbacks::add,
        value -> { throw new AssertionError("must not publish"); }, failures::add, () -> {});
    future.completeExceptionally(rejected);
    callbacks.remove().run();

    assertEquals(List.of(rejected), failures);
  }

  @Test
  void exceptionWhilePublishingIsDeliveredAsFailure() {
    var future = new CompletableFuture<String>();
    var callbacks = new ArrayDeque<Runnable>();
    var failures = new ArrayList<Throwable>();
    var problem = new IllegalArgumentException("invalid calculated output");

    CalculationCompletions.subscribe(future, () -> true, callbacks::add,
        value -> { throw problem; }, failures::add, () -> {});
    future.complete("value");
    callbacks.remove().run();

    assertEquals(List.of(problem), failures);
  }

  @Test
  void supersededSuccessIsIgnoredEvenIfAlreadyQueued() {
    var current = new AtomicBoolean(true);
    var future = new CompletableFuture<String>();
    var callbacks = new ArrayDeque<Runnable>();
    var published = new ArrayList<String>();

    CalculationCompletions.subscribe(future, current::get, callbacks::add,
        published::add, problem -> { throw new AssertionError(problem); }, () -> {});
    future.complete("obsolete");
    current.set(false);
    callbacks.remove().run();

    assertTrue(published.isEmpty());
  }
}
