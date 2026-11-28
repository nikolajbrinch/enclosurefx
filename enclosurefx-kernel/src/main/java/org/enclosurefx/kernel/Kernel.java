package org.enclosurefx.kernel;

public interface Kernel extends AutoCloseable {

  <T> Execution<T> submit(KernelTask<T> task);

  <A, T> Execution<T> submit(Execution<A> dependency, ContextFunction<A, T> task);

  <A, B, T> Execution<T> submit(Execution<A> first, Execution<B> second, ContextBiFunction<A, B, T> task);

  <T> ExecutionSlot<T> slot(PreviousExecutionPolicy policy);

  static Kernel create() {
    return DefaultKernel.create();
  }

  @Override
  void close();
}
