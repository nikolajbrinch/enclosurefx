package org.enclosurefx.kernel;

import java.util.Optional;

public interface ExecutionSlot<T> {

  Execution<T> submit(KernelTask<T> task);

  Optional<Execution<T>> current();

  void cancel();
}
