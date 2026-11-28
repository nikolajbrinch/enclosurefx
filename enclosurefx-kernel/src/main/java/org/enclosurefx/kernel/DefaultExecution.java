package org.enclosurefx.kernel;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Future;

final class DefaultExecution<T> implements Execution<T> {

  private final Future<?> task;
  private final CompletableFuture<T> result;

  DefaultExecution(
      Future<?> task,
      CompletableFuture<T> result
  ) {
    this.task = task;
    this.result = result;
  }

  @Override
  public CompletionStage<T> stage() {
    return result;
  }

  @Override
  public boolean cancel() {
    var cancelled = task.cancel(true);

    if (cancelled) {
      result.cancel(false);
    }

    return cancelled;
  }

  @Override
  public boolean isCancelled() {
    return task.isCancelled()
        || result.isCancelled();
  }

  @Override
  public boolean isDone() {
    return result.isDone();
  }
}
