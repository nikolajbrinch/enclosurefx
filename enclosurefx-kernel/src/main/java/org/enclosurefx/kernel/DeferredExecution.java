package org.enclosurefx.kernel;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

final class DeferredExecution<T> implements Execution<T> {

  private final CompletableFuture<T> result;
  private final Consumer<Future<?>> onCancel;

  private final AtomicReference<Future<?>> task =
      new AtomicReference<>();

  private final AtomicBoolean cancelled =
      new AtomicBoolean();

  DeferredExecution(CompletableFuture<T> result, Consumer<Future<?>> onCancel) {
    this.result = result;
    this.onCancel = onCancel;
  }

  void attach(Future<?> future) {
    if (!task.compareAndSet(null, future)) {
      throw new IllegalStateException(
          "Execution already has a task"
      );
    }

    if (cancelled.get()) {
      cancelTask(future);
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
      cancelTask(future);
    }

    return true;
  }

  private void cancelTask(Future<?> future) {
    future.cancel(true);
    onCancel.accept(future);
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
