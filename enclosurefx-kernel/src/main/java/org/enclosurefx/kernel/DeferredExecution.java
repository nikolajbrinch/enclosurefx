package org.enclosurefx.kernel;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

final class DeferredExecution<T> implements Execution<T> {

  private final CompletableFuture<T> result;

  private final AtomicReference<Future<?>> task =
      new AtomicReference<>();

  private final AtomicBoolean cancelled =
      new AtomicBoolean();

  DeferredExecution(
      CompletableFuture<T> result
  ) {
    this.result = result;
  }

  void attach(Future<?> future) {
    if (!task.compareAndSet(null, future)) {
      throw new IllegalStateException(
          "Execution already has a task"
      );
    }

    if (cancelled.get()) {
      future.cancel(true);
    }
  }

  @Override
  public CompletionStage<T> stage() {
    return result;
  }

  @Override
  public boolean cancel() {
    if (!cancelled.compareAndSet(false, true)) {
      return false;
    }

    result.cancel(false);

    var future = task.get();

    if (future != null) {
      future.cancel(true);
    }

    return true;
  }

  @Override
  public boolean isCancelled() {
    return cancelled.get()
        || result.isCancelled();
  }

  @Override
  public boolean isDone() {
    return result.isDone();
  }
}
