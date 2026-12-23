package org.enclosurefx.kernel;

import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class DefaultKernel implements Kernel {

  private final ExecutorService executor;

  public DefaultKernel(ExecutorService executor) {
    this.executor = executor;
  }

  public static DefaultKernel create() {
    return create(Runtime.getRuntime().availableProcessors());
  }

  /**
   * Limit concurrently running calculations without imposing an arbitrary
   * upper bound on the number of requested designs. Superseded queued tasks
   * are still evicted by cancellation.
   */
  public static DefaultKernel create(int workers) {
    if (workers < 1) {
      throw new IllegalArgumentException("workers must be positive");
    }

    var executor = new ThreadPoolExecutor(
        workers,
        workers,
        0L,
        TimeUnit.MILLISECONDS,
        new java.util.concurrent.LinkedBlockingQueue<>(),
        new ThreadPoolExecutor.AbortPolicy()
    );

    return new DefaultKernel(executor);
  }

  @Override
  public <T> Execution<T> submit(KernelTask<T> task) {
    var result = new CompletableFuture<T>();
    var execution = new DeferredExecution<T>(result, this::evictCancelledTask);

    schedule(execution, result, context -> task.execute(context));

    return execution;
  }

  @Override
  public <A, T> Execution<T> submit(Execution<A> dependency, ContextFunction<A, T> task) {
    var result = new CompletableFuture<T>();
    var execution = new DeferredExecution<T>(result, this::evictCancelledTask);

    dependency.stage().whenComplete((value, error) -> {
      if (error != null) {
        completeFromDependency(result, error);
        return;
      }

      if (execution.isCancelled()) {
        return;
      }

      schedule(execution, result, context -> task.apply(context, value));
    });

    return execution;
  }

  @Override
  public <A, B, T> Execution<T> submit(Execution<A> first, Execution<B> second, ContextBiFunction<A, B, T> task) {
    var result = new CompletableFuture<T>();
    var execution = new DeferredExecution<T>(result, this::evictCancelledTask);

    first.stage().thenCombine(second.stage(), Pair::new).whenComplete((values, error) -> {
      if (error != null) {
        completeFromDependency(result, error);
        return;
      }

      if (execution.isCancelled()) {
        return;
      }

      schedule(execution, result, context -> task.apply(context, values.first(), values.second()));
    });

    return execution;
  }

  @Override
  public <T> ExecutionSlot<T> slot(PreviousExecutionPolicy policy) {
    return new DefaultExecutionSlot<>(this, policy);
  }

  @Override
  public void close() {
    executor.close();
  }

  /**
   * Future.cancel() prevents execution but does not remove a FutureTask from
   * ThreadPoolExecutor's work queue. Evict cancelled queued work so superseded
   * generations cannot continue consuming bounded scheduling capacity.
   * Other ExecutorService implementations retain their own cancellation policy.
   */
  private void evictCancelledTask(Future<?> future) {
    if (executor instanceof ThreadPoolExecutor pool && future instanceof Runnable queued) {
      pool.remove(queued);
    }
  }

  private <T> void schedule(DeferredExecution<T> execution, CompletableFuture<T> result, KernelTask<T> task) {
    if (execution.isCancelled()) {
      return;
    }

    try {
      var future = executor.submit(() -> {
        var context = new DefaultTaskContext();

        try {
          context.checkCancelled();

          var value = task.execute(context);

          context.checkCancelled();

          result.complete(value);

        } catch (CancellationException e) {
          result.cancel(false);

        } catch (Throwable e) {
          result.completeExceptionally(e);
        }
      });

      execution.attach(future);

    } catch (RejectedExecutionException e) {
      result.completeExceptionally(e);
    }
  }

  private static void completeFromDependency(CompletableFuture<?> result, Throwable error) {
    var cause = unwrap(error);

    if (cause instanceof CancellationException) {
      result.cancel(false);
    } else {
      result.completeExceptionally(cause);
    }
  }

  private static Throwable unwrap(Throwable error) {
    if (error instanceof CompletionException completion && completion.getCause() != null) {
      return completion.getCause();
    }

    return error;
  }

  private record Pair<A, B>(A first, B second) {

  }
}
