package org.enclosurefx.kernel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Deterministic constrained-pool checks for bounded kernel scheduling. */
final class DefaultKernelSchedulingTest {

  @Test
  @Timeout(10)
  void cancellingQueuedTaskReleasesCapacityImmediately() throws Exception {
    var pool = constrainedPool();
    var kernel = new DefaultKernel(pool);
    var started = new CountDownLatch(1);
    var release = new CountDownLatch(1);
    try {
      var running = kernel.submit(context -> {
        started.countDown();
        release.await();
        return "running";
      });
      assertTrue(started.await(5, TimeUnit.SECONDS));

      var stale = kernel.submit(context -> "stale");
      assertEquals(1, pool.getQueue().size());

      assertTrue(stale.cancel());
      assertTrue(stale.isCancelled());
      assertEquals(0, pool.getQueue().size(),
          "Cancelled FutureTask must be removed from the bounded queue");

      var replacement = kernel.submit(context -> "replacement");
      assertFalse(replacement.isDone(), "Replacement should wait behind the running task");
      release.countDown();
      assertEquals("running", running.stage().toCompletableFuture().get(5, TimeUnit.SECONDS));
      assertEquals("replacement",
          replacement.stage().toCompletableFuture().get(5, TimeUnit.SECONDS));
    } finally {
      release.countDown();
      kernel.close();
    }
  }

  @Test
  @Timeout(10)
  void repeatedSupersededTasksDoNotFillQueue() throws Exception {
    var pool = constrainedPool();
    var kernel = new DefaultKernel(pool);
    var started = new CountDownLatch(1);
    var release = new CountDownLatch(1);
    var executed = new AtomicInteger();
    try {
      kernel.submit(context -> {
        started.countDown();
        release.await();
        return "running";
      });
      assertTrue(started.await(5, TimeUnit.SECONDS));

      for (int i = 0; i < 100; i++) {
        var superseded = kernel.submit(context -> {
          executed.incrementAndGet();
          return "stale";
        });
        assertTrue(superseded.cancel());
        assertTrue(pool.getQueue().isEmpty(),
            "Cancellation must reclaim the queue slot before the next submission");
      }

      var current = kernel.submit(context -> {
        executed.incrementAndGet();
        return "current";
      });
      release.countDown();
      assertEquals("current", current.stage().toCompletableFuture().get(5, TimeUnit.SECONDS));
      assertEquals(1, executed.get(), "No superseded queued task should execute");
    } finally {
      release.countDown();
      kernel.close();
    }
  }

  @Test
  @Timeout(10)
  void saturationRejectsNewWorkAndCompletesItsStageExceptionally() throws Exception {
    var pool = constrainedPool();
    var kernel = new DefaultKernel(pool);
    var started = new CountDownLatch(1);
    var release = new CountDownLatch(1);
    try {
      kernel.submit(context -> {
        started.countDown();
        release.await();
        return "running";
      });
      assertTrue(started.await(5, TimeUnit.SECONDS));
      var queued = kernel.submit(context -> "queued");
      assertEquals(1, pool.getQueue().size());

      var rejected = kernel.submit(context -> "rejected");
      var failure = assertThrows(CompletionException.class,
          () -> rejected.stage().toCompletableFuture().join());
      assertInstanceOf(RejectedExecutionException.class, failure.getCause());
      assertTrue(rejected.isDone());
      assertFalse(queued.isCancelled());
    } finally {
      release.countDown();
      kernel.close();
    }
  }

  @Test
  @Timeout(10)
  void cancelledDependencyNeverSubmitsWhenItEventuallyCompletes() throws Exception {
    var pool = constrainedPool();
    var kernel = new DefaultKernel(pool);
    var started = new CountDownLatch(1);
    var release = new CountDownLatch(1);
    try {
      var running = kernel.submit(context -> {
        started.countDown();
        release.await();
        return "running";
      });
      assertTrue(started.await(5, TimeUnit.SECONDS));
      var waiting = kernel.submit(running, (context, value) -> "dependent");
      assertTrue(waiting.cancel());
      release.countDown();
      assertEquals("running", running.stage().toCompletableFuture().get(5, TimeUnit.SECONDS));
      assertTrue(pool.getQueue().isEmpty());
      assertTrue(waiting.isCancelled());
    } finally {
      release.countDown();
      kernel.close();
    }
  }

  @Test
  @Timeout(10)
  void cancellingQueuedDependentTaskReleasesCapacity() throws Exception {
    var pool = constrainedPool();
    var kernel = new DefaultKernel(pool);
    var started = new CountDownLatch(1);
    var release = new CountDownLatch(1);
    var trigger = new CompletableFuture<String>();
    try {
      kernel.submit(context -> {
        started.countDown();
        release.await();
        return "running";
      });
      assertTrue(started.await(5, TimeUnit.SECONDS));

      Execution<String> dependency = new Execution<>() {
        @Override public CompletionStage<String> stage() { return trigger; }
        @Override public boolean cancel() { return trigger.cancel(false); }
        @Override public boolean isCancelled() { return trigger.isCancelled(); }
        @Override public boolean isDone() { return trigger.isDone(); }
      };
      var dependent = kernel.submit(dependency, (context, value) -> "dependent");
      trigger.complete("ready");
      assertEquals(1, pool.getQueue().size(), "Completed dependency must schedule its task");

      assertTrue(dependent.cancel());
      assertTrue(pool.getQueue().isEmpty(),
          "Cancellation of a queued dependent task must reclaim capacity");

      var replacement = kernel.submit(context -> "replacement");
      release.countDown();
      assertEquals("replacement", replacement.stage().toCompletableFuture()
          .get(5, TimeUnit.SECONDS));
    } finally {
      release.countDown();
      kernel.close();
    }
  }

  private static ThreadPoolExecutor constrainedPool() {
    return new ThreadPoolExecutor(
        1, 1, 0, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(1),
        new ThreadPoolExecutor.AbortPolicy());
  }

}
