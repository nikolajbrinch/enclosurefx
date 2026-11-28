package org.enclosurefx.kernel;

@FunctionalInterface
public interface KernelTask<T> {

  T execute(TaskContext context) throws Exception;
}
