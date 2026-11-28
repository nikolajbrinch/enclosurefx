package org.enclosurefx.kernel;

import java.util.Optional;

final class DefaultExecutionSlot<T> implements ExecutionSlot<T> {

  private final Kernel kernel;
  private final PreviousExecutionPolicy previousExecutionPolicy;

  private Execution<T> current;

  DefaultExecutionSlot(
      Kernel kernel,
      PreviousExecutionPolicy previousExecutionPolicy
  ) {
    this.kernel = kernel;
    this.previousExecutionPolicy = previousExecutionPolicy;
  }

  @Override
  public synchronized Execution<T> submit(KernelTask<T> task) {
    previousExecutionPolicy.beforeSubmit(current);

    var next = kernel.submit(task);

    current = next;

    return next;
  }

  @Override
  public synchronized Optional<Execution<T>> current() {
    return Optional.ofNullable(current);
  }

  @Override
  public synchronized void cancel() {
    if (current != null) {
      current.cancel();
      current = null;
    }
  }
}
